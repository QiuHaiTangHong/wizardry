package top.begonia.wizardry.api.client.particle.extension;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.core.data.IResultData;

import java.util.List;
import java.util.function.Function;

public class MutableDoubleSpriteSet implements IResultData {
    private final List<TextureAtlasSprite> sprites;
    private final int rowCount;
    private final int framesPerRow;

    public MutableDoubleSpriteSet(List<TextureAtlasSprite> newSprites, int rowCount) {
        this.sprites = newSprites;
        this.rowCount = Math.max(1, rowCount);
        this.framesPerRow = this.sprites.isEmpty() ? 0 : (this.sprites.size() + this.rowCount - 1) / this.rowCount;
    }

    public int getRandomVariantIndex(@NonNull RandomSource random) {
        return random.nextInt(this.rowCount);
    }

    public int getRandomVariantIndex(@NonNull Function<Integer, Integer> operation) {
        return operation.apply(this.sprites.size());
    }

    public TextureAtlasSprite getSprite(int rowIndex, int age, int lifetime) {
        List<TextureAtlasSprite> row = this.getRow(rowIndex);
        int frameIndex = lifetime <= 0 ? 0 :
                Mth.floor((float) age / (float) lifetime * (float) (row.size() - 1));
        int clamped = Math.clamp(frameIndex, 0, row.size() - 1);
        return row.get(clamped);
    }

    public TextureAtlasSprite getSprite(int index) {
        if (index < this.sprites.size() && index >= 0) {
            return this.sprites.get(index);
        }
        throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + this.sprites.size());
    }

    private @NonNull List<TextureAtlasSprite> getRow(int rowIndex) {
        if (this.sprites.isEmpty()) {
            throw new IllegalStateException("Attempted to access an unbound particle sprite set! Check the reload process.");
        }

        int safeRowIndex = (int) Mth.clampedLerp(rowIndex, 0, this.rowCount - 1);
        int start = safeRowIndex * this.framesPerRow;
        int end = Math.min(start + this.framesPerRow, this.sprites.size());

        if (start >= end) {
            throw new IllegalStateException("Empty row configuration in particle sprite set! Row: " + safeRowIndex);
        }

        return this.sprites.subList(start, end);
    }

    public boolean isEmpty() {
        return this.sprites.isEmpty();
    }

    public int getRowCount() {
        return this.rowCount;
    }

    @Override
    public Class<? extends IResultData> getDataClass() {
        return MutableDoubleSpriteSet.class;
    }
}
