package nico.bucketheads.util.color;

import net.minecraft.util.math.MathHelper;

public class ColorHelper {
    public static Float[] toObjArray(float[] array) {
        Float[] obj = new Float[array.length];
        for (int i = 0; i < array.length; i++) {
            obj[i] = array[i];
        }
        return obj;
    }

    public static int[] floatsToInt(float[] floats) {
        int[] integers = new int[floats.length];

        for (int i = 0; i < floats.length; i++) {
            integers[i] = Math.round(floats[i] * 1_000f);
        }

        return integers;
    }

    public static float[] intsToFloats(int[] integers) {
        float[] floats = new float[integers.length];

        for (int i = 0; i < integers.length; i++) {
            floats[i] = integers[i] / 1_000f;
        }

        return floats;
    }

    public static float[] toPrimitive(Float[] floats) {
        float[] primitives = new float[floats.length];

        for (int i = 0; i < floats.length; i++) {
            primitives[i] = floats[i];
        }

        return primitives;
    }

    public static Float[] add(Float[]... arrays) {
        Float[] arrayResult = arrays[0];

        for(int i = 1;i < arrays.length;i++){
            for(int j = 0;j < arrays[i].length;j++){
                arrayResult[i] += arrays[i][j];
            }
        }

        return arrayResult;
    }

    public static Float[] divide(Float[]... arrays) {
        Float[] arrayResult = arrays[0];

        for(int i = 1;i < arrays.length;i++){
            for(int j = 0;j < arrays[i].length;j++){
                arrayResult[i] /= arrays[i][j];
            }
        }

        return arrayResult;
    }

    public static Float[] multiply(Float[]... arrays) {
        Float[] arrayResult = arrays[0];

        for(int i = 1;i < arrays.length;i++){
            for(int j = 0;j < arrays[i].length;j++){
                arrayResult[i] *= arrays[i][j];
            }
        }

        return arrayResult;
    }

    public static Float[] subtract(Float[]... arrays) {
        Float[] arrayResult = arrays[0];

        for(int i = 1;i < arrays.length;i++){
            for(int j = 0;j < arrays[i].length;j++){
                arrayResult[i] -= arrays[i][j];
            }
        }

        return arrayResult;
    }

    public static Float[] lerp(float strength, Float[]... arrays) {
        Float[] arrayResult = arrays[0];

        for(int i = 1;i < arrays.length;i++){
            for(int j = 0;j < arrays[i].length;j++){
                arrayResult[i] = MathHelper.lerp(strength, arrayResult[i], arrays[i][j]);
            }
        }

        return arrayResult;
    }

    public static Float[] blendColors(Float[]... colors) {
        if (colors == null || colors.length == 0) {
            return new Float[]{0f, 0f, 0f};
        }

        int[] rgbSum = new int[3];
        int brightnessSum = 0;
        int count = 0;

        for (Float[] color : colors) {
            if (color == null || color.length < 3) continue;

            int r = (int)(color[0] * 255.0F);
            int g = (int)(color[1] * 255.0F);
            int b = (int)(color[2] * 255.0F);

            brightnessSum += Math.max(r, Math.max(g, b));
            rgbSum[0] += r;
            rgbSum[1] += g;
            rgbSum[2] += b;
            count++;
        }

        if (count == 0) {
            return new Float[]{0f, 0f, 0f};
        }

        int rAvg = rgbSum[0] / count;
        int gAvg = rgbSum[1] / count;
        int bAvg = rgbSum[2] / count;

        float avgBrightness = (float) brightnessSum / (float) count;
        float maxChannel = Math.max(rAvg, Math.max(gAvg, bAvg));

        if (maxChannel > 0) {
            rAvg = (int)((float) rAvg * avgBrightness / maxChannel);
            gAvg = (int)((float) gAvg * avgBrightness / maxChannel);
            bAvg = (int)((float) bAvg * avgBrightness / maxChannel);
        }

        return new Float[]{
                rAvg / 255.0F,
                gAvg / 255.0F,
                bAvg / 255.0F
        };
    }
}
