package top.begonia.wizardry.api.core.data;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.resource.ContextAwareReloadListener;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.core.event.data.DataParserBefore;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public abstract class AbstractDataManager extends ContextAwareReloadListener implements PreparableReloadListener {
    protected Map<Identifier, IDataParser<IResultData, IParserContext, IResultData>> parserRegistry;
    protected Map<Class<? extends IResultData>, Map<Identifier, ? extends IResultData>> storageSnapshot;
    protected final static Codec<JsonElement> CODEC = Codec.PASSTHROUGH.xmap(
            dynamic -> dynamic.convert(JsonOps.INSTANCE).getValue(),
            json -> new Dynamic<>(JsonOps.INSTANCE, json)
    );
    protected final FileToIdConverter lister;

    public AbstractDataManager(
            FileToIdConverter path
    ) {
        this.lister = path;
        this.storageSnapshot = new HashMap<>();
    }

    protected void recollect() {
        if (this.parserRegistry == null || this.parserRegistry.isEmpty()) {
            Map<Identifier, IDataParser<IResultData, IParserContext, IResultData>> result = this.getParserRegistry();
            this.parserRegistry = ImmutableMap.copyOf(result);
        }
    }

    protected abstract Map<Identifier, IDataParser<IResultData, IParserContext, IResultData>> getParserRegistry();

    public <T extends IResultData> Optional<T> getData(Identifier id, Class<T> expectedType) {
        Map<Class<? extends IResultData>, Map<Identifier, ? extends IResultData>> currentStorage = storageSnapshot;
        Map<Identifier, ? extends IResultData> typeMap = currentStorage.get(expectedType);
        if (typeMap != null) {
            Object data = typeMap.get(id);
            if (expectedType.isInstance(data)) {
                return Optional.of(expectedType.cast(data));
            }
        }
        return Optional.empty();
    }

    @SuppressWarnings("unchecked") // 闭嘴IDEA
    public <T extends IResultData> Map<Identifier, T> getAllDataByType(Class<T> expectedType) {
        Map<Identifier, ? extends IResultData> typeMap = this.storageSnapshot.get(expectedType);
        if (typeMap != null) {
            return (Map<Identifier, T>) typeMap;
        }
        return Map.of();
    }

    protected boolean listerFilter(Identifier finalId, Identifier location, Resource resource) {
        return true;
    }

    protected Identifier cleanseIdentifier(Identifier originalId) {
        return originalId;
    }

    @Override
    public final @NonNull CompletableFuture<Void> reload(
            PreparableReloadListener.@NonNull SharedState currentReload,
            @NonNull Executor taskExecutor,
            PreparableReloadListener.@NonNull PreparationBarrier preparationBarrier,
            @NonNull Executor reloadExecutor
    ) {
        ResourceManager manager = currentReload.resourceManager();
        CompletableFuture<Map<Identifier, JsonElement>> mapCompletableFuture = CompletableFuture.supplyAsync(() -> this.prepare(manager, Profiler.get()), taskExecutor);
        Objects.requireNonNull(preparationBarrier);
        return mapCompletableFuture.thenCompose(preparationBarrier::wait).thenAcceptAsync((preparations) -> this.apply(preparations, manager, Profiler.get(), currentReload), reloadExecutor);
    }

    protected @NonNull Map<Identifier, JsonElement> prepare(@NonNull ResourceManager resourceManager, @NonNull ProfilerFiller profilerFiller) {
        profilerFiller.push("prepare");
        Map<Identifier, JsonElement> result = new HashMap<>();
        Codec<Optional<JsonElement>> conditionalCodec = ConditionalOps.createConditionalCodec(CODEC);

        profilerFiller.push("listResources");
        for (Map.Entry<Identifier, Resource> entry : this.lister.listMatchingResources(resourceManager).entrySet()) {
            Identifier location = entry.getKey();
            Identifier originalId = this.lister.fileToId(location);
            Identifier finalId = this.cleanseIdentifier(originalId);
            if (!this.listerFilter(finalId, location, entry.getValue())) {
                Wizardry.LOGGER.debug("资源 '{}' (物理路径: '{}') 未通过 ListerFilter 测试，已跳过", finalId, location);
                continue;
            }
            try (Reader reader = entry.getValue().openAsReader()) {
                conditionalCodec.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).ifSuccess((parsed) -> {
                    if (parsed.isEmpty()) {
                        Wizardry.LOGGER.debug("跳过加载数据文件 '{}'，因为不满足 '{}' 加载条件", finalId, ConditionalOps.DEFAULT_CONDITIONS_KEY);
                    } else if (result.putIfAbsent(finalId, parsed.get()) != null) {
                        throw new IllegalStateException("重复的 Wizardry 数据文件，洗涤后逻辑 ID 冲突: " + finalId);
                    }
                }).ifError((error) -> Wizardry.LOGGER.error("无法解析数据文件 '{}': {}", finalId, error));
            } catch (Exception e) {
                Wizardry.LOGGER.error("从物理路径 '{}' 解析 '{}' 数据时发生异常", location, resourceManager.getNamespaces(), e);
            }
        }
        profilerFiller.pop(); // listResources

        profilerFiller.pop(); // prepare
        return result;
    }

    protected void apply(
            @NonNull Map<Identifier, JsonElement> identifierJsonElementMap,
            @NonNull ResourceManager resourceManager,
            @NonNull ProfilerFiller profilerFiller,
            PreparableReloadListener.@NonNull SharedState currentReload
    ) {
        ImmutableMap<Identifier, JsonElement> immutableJsonMap = ImmutableMap.copyOf(identifierJsonElementMap);
        Map<Identifier, IParserContext> parserContexts = new HashMap<>();
        ModLoader.postEvent(new DataParserBefore(parserContexts));
        Map<IDataParser<IResultData, IParserContext, IResultData>, Map<Identifier, IResultData>> workingMap = new HashMap<>();
        this.recollect();
        int totalLoaded = 0;
        int failedCount = 0;
        for (Map.Entry<Identifier, JsonElement> entry : identifierJsonElementMap.entrySet()) {
            Identifier location = entry.getKey();
            JsonElement element = entry.getValue();
            if (element instanceof JsonObject jsonObject && jsonObject.has("parser")) {
                String parserStr = jsonObject.get("parser").getAsString();
                Identifier parserId = Identifier.tryParse(parserStr);
                if (parserId == null) {
                    Wizardry.LOGGER.error("wizardry:解析数据 '{}' 失败: 声明的 parser 命名空间格式非法 -> '{}'", location, parserStr);
                    failedCount++;
                    continue;
                }
                jsonObject.remove("parser");
                IDataParser<IResultData, IParserContext, IResultData> parser = this.parserRegistry.get(parserId);
                if (parser == null) {
                    Wizardry.LOGGER.error("wizardry:解析数据 '{}' 失败: 找不到已注册的解析器 '{}'.", location, parserId);
                    failedCount++;
                    continue;
                }
                JsonElement mergeResult = parser.mergeElement(jsonObject, immutableJsonMap);
                if (mergeResult instanceof JsonObject mergeJson) {
                    try {
                        IResultData result = this.safeExecutePipeline(parser, mergeJson, profilerFiller);
                        if (result == null) {
                            Wizardry.LOGGER.error("wizardry:解析数据 '{}' 失败: 解析器 [{}] 无法反序列化此数据，返回了 null (请检查控制台上的 Codec 具体报错)",
                                    parser.getClass().getSimpleName(), location);
                            failedCount++;
                            continue;
                        }
                        workingMap.computeIfAbsent(parser, _ -> new HashMap<>()).put(location, result);
                        totalLoaded++;
                    } catch (Exception e) {
                        Wizardry.LOGGER.error(
                                "wizardry:解析数据 '{}' 时发生严重崩溃！正在使用的解析器: [{}]",
                                location, parser.getClass().getName(), e
                        );
                        failedCount++;
                    }
                }
            }
        }
        Map<Class<IResultData>, Map<Identifier, IResultData>> immutableStorage = new HashMap<>();
        for (Map.Entry<IDataParser<IResultData, IParserContext, IResultData>, Map<Identifier, IResultData>> entry : workingMap.entrySet()) {
            IDataParser<IResultData, IParserContext, IResultData> parser = entry.getKey();
            for (Map.Entry<Identifier, IResultData> idDataEntry : entry.getValue().entrySet()) {
                Identifier id = idDataEntry.getKey();
                IResultData tempData = idDataEntry.getValue();
                IResultData result = parser.transformItemToResult(id, tempData, null, currentReload, resourceManager);
                if (result.isResult()) {
                    immutableStorage.computeIfAbsent((Class<IResultData>) result.getClass(), _ -> new HashMap<>()).put(id, result);
                }
            }
        }
        this.storageSnapshot = Map.copyOf(immutableStorage);
        if (failedCount > 0) {
            Wizardry.LOGGER.warn(
                    "{} 数据重载完成: 成功加载 {} 项配置，发现 {} 项配置解析失败!",
                    resourceManager.getNamespaces(), totalLoaded, failedCount
            );
        } else {
            Wizardry.LOGGER.info(
                    "{} 数据重载完成: 共通过类型隔离成功加载了 {} 项新配置",
                    resourceManager.getNamespaces(), totalLoaded
            );
        }
    }

    private IResultData safeExecutePipeline(
            @NonNull IDataParser<? extends IResultData, ? extends IParserContext, ? extends IResultData> parser,
            JsonElement element,
            @NonNull ProfilerFiller profilerFiller
    ) {
        profilerFiller.push("parserItem");
        IResultData rawData = parser.parserItem(element);
        profilerFiller.pop();
        return rawData;
    }
}
