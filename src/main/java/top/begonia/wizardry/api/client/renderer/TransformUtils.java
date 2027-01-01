package top.begonia.wizardry.api.client.renderer;

import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;

public class TransformUtils {
    public static @NonNull Vec3 transform(
            @NonNull Vec3 origin,
            Quaternionf rotation,
            double lx, double ly, double lz
    ) {
        Vector3f v = new Vector3f((float) lx, (float) ly, (float) lz).rotate(rotation);
        return new Vec3(origin.x + v.x, origin.y + v.y, origin.z + v.z);
    }
}
