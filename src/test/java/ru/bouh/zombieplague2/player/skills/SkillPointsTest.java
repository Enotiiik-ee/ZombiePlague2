package ru.bouh.zombieplague2.player.skills;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;

/** Standalone check using Minecraft NBT; run main with the Forge development classpath. */
public final class SkillPointsTest {
    public static void main(String[] args) throws IOException {
        legacyIdsAndSkillIsolation();
        pointsStayWithinBounds();
        creativeAndDisabledProgressionDoNotChangeStoredPoints();
        cloneCopiesOnlySkillPoints();
        pointsSurviveNbtRoundTrip();
        System.out.println("SkillPointsTest: 5 checks passed");
    }

    private static void pointsSurviveNbtRoundTrip() throws IOException {
        CompoundTag data = new CompoundTag();
        SkillPoints.addPoints(data, Skill.SURVIVOR, 7, false, true);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        NbtIo.writeCompressed(data, output);
        CompoundTag reloaded = NbtIo.readCompressed(new ByteArrayInputStream(output.toByteArray()));
        expect(7, SkillPoints.getPoints(reloaded, Skill.SURVIVOR, false, true));
        expect(0, SkillPoints.getPoints(reloaded, Skill.MINER, false, true));
    }

    private static void legacyIdsAndSkillIsolation() {
        CompoundTag data = new CompoundTag();
        Skill[] legacyOrder = {Skill.HUNTER, Skill.FISHER, Skill.GUNSMITH, Skill.MINER, Skill.SURVIVOR, Skill.FARMER};
        for (int i = 0; i < legacyOrder.length; i++) {
            expect(0, SkillPoints.getPoints(data, legacyOrder[i], false, true));
            expect(i + 1, SkillPoints.addPoints(data, legacyOrder[i], i + 1, false, true));
        }
        for (int i = 0; i < legacyOrder.length; i++) {
            expect(i + 1, data.getInt("skill_zp_" + i));
            expect(i + 1, SkillPoints.getPoints(data, legacyOrder[i], false, true));
        }
    }

    private static void pointsStayWithinBounds() {
        CompoundTag data = new CompoundTag();
        expect(9, SkillPoints.addPoints(data, Skill.FISHER, 9, false, true));
        expect(10, SkillPoints.addPoints(data, Skill.FISHER, 1, false, true));
        expect(10, SkillPoints.addPoints(data, Skill.FISHER, Integer.MAX_VALUE, false, true));
        expect(0, SkillPoints.addPoints(data, Skill.FISHER, Integer.MIN_VALUE, false, true));
    }

    private static void creativeAndDisabledProgressionDoNotChangeStoredPoints() {
        CompoundTag data = new CompoundTag();
        expect(3, SkillPoints.addPoints(data, Skill.FARMER, 3, false, true));
        expect(10, SkillPoints.getPoints(data, Skill.FARMER, true, true));
        expect(10, SkillPoints.getPoints(data, Skill.FARMER, false, false));
        expect(10, SkillPoints.addPoints(data, Skill.FARMER, 1, true, true));
        expect(10, SkillPoints.addPoints(data, Skill.FARMER, 1, false, false));
        expect(3, SkillPoints.getPoints(data, Skill.FARMER, false, true));
    }

    private static void cloneCopiesOnlySkillPoints() {
        CompoundTag original = new CompoundTag();
        original.putInt("skill_zp_2", 8);
        original.putInt("unrelated", 1);
        CompoundTag clone = new CompoundTag();
        clone.putInt("unrelated", 5);
        SkillPoints.copyPoints(original, clone);
        expect(8, SkillPoints.getPoints(clone, Skill.GUNSMITH, false, true));
        expect(0, SkillPoints.getPoints(clone, Skill.HUNTER, false, true));
        expect(5, clone.getInt("unrelated"));
        SkillPoints.addPoints(clone, Skill.GUNSMITH, 1, false, true);
        expect(8, original.getInt("skill_zp_2"));
    }

    private static void expect(int expected, int actual) {
        if (expected != actual) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }
}
