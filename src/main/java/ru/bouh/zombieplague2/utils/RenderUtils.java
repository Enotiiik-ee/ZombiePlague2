package ru.bouh.zombieplague2.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.ChatFormatting;

/**
 * 1.7.10 ru.BouH_.utils.RenderUtils. Only the pure tooltip formatting helpers are ported here;
 * the GL helpers (renderIcon, drawStringInSquare, renderArm, ...) belong to the client subbatch.
 */
public final class RenderUtils {
    private RenderUtils() {
    }

    public static String getModifiedValueBiggerWorse(float value, float mod) {
        ChatFormatting color = ChatFormatting.GRAY;
        if (mod > 1.0F) {
            color = ChatFormatting.RED;
        } else if (mod < 1.0F) {
            color = ChatFormatting.GREEN;
        }
        BigDecimal bigDecimal = new BigDecimal(String.valueOf(value * mod));
        String number = bigDecimal.setScale(2, RoundingMode.FLOOR).toString();
        if (number.endsWith("0")) {
            number = number.substring(0, number.length() - 1);
        }
        return color + number;
    }

    public static String getModifiedValueBiggerBetter(float value, float mod) {
        ChatFormatting color = ChatFormatting.GRAY;
        if (mod > 1.0F) {
            color = ChatFormatting.GREEN;
        } else if (mod < 1.0F) {
            color = ChatFormatting.RED;
        }
        BigDecimal bigDecimal = new BigDecimal(String.valueOf(value * mod));
        String number = bigDecimal.setScale(2, RoundingMode.FLOOR).toString();
        if (number.endsWith("0")) {
            number = number.substring(0, number.length() - 1);
        }
        return color + number;
    }
}
