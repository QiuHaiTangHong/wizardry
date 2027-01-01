package top.begonia.wizardry.api.client.particle.extension;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.core.data.IResultData;

import java.util.List;
import java.util.function.Function;

public class MutableDoubleSpriteSet implements IResultData {
    private final List<TextureEntry> entries;
    private final int rowCount;
    private final int framesPerRow;

    public MutableDoubleSpriteSet(List<TextureEntry> newEntries, int rowCount) {
        this.entries = newEntries;
        this.rowCount = Math.max(1, rowCount);
        this.framesPerRow = this.entries.isEmpty() ? 0 : (this.entries.size() + this.rowCount - 1) / this.rowCount;
    }

    public int getRandomVariantIndex(@NonNull RandomSource random) {
        return random.nextInt(this.rowCount);
    }

    public int getRandomVariantIndex(@NonNull Function<Integer, Integer> operation) {
        return operation.apply(this.entries.size());
    }

    public TextureEntry getEntry(int rowIndex, int age, int lifetime) {
        List<TextureEntry> row = this.getRow(rowIndex);
        int frameIndex = lifetime <= 0 ? 0 :
                Mth.floor((float) age / (float) lifetime * (float) (row.size() - 1));
        int clamped = Math.clamp(frameIndex, 0, row.size() - 1);
        return row.get(clamped);
    }

    public TextureEntry getEntry(int index) {
        if (index < this.entries.size() && index >= 0) {
            return this.entries.get(index);
        }
        throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + this.entries.size());
    }

    private @NonNull List<TextureEntry> getRow(int rowIndex) {
        if (this.entries.isEmpty()) {
            throw new IllegalStateException("Attempted to access an unbound particle sprite set! Check the reload process.");
        }

        int safeRowIndex = (int) Mth.clampedLerp(rowIndex, 0, this.rowCount - 1);
        int start = safeRowIndex * this.framesPerRow;
        int end = Math.min(start + this.framesPerRow, this.entries.size());

        if (start >= end) {
            throw new IllegalStateException("Empty row configuration in particle sprite set! Row: " + safeRowIndex);
        }

        return this.entries.subList(start, end);
    }

    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    public int getRowCount() {
        return this.rowCount;
    }

    @Override
    public Class<? extends IResultData> getDataClass() {
        return MutableDoubleSpriteSet.class;
    }
}