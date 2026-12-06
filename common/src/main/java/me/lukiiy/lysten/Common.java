package me.lukiiy.lysten;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import me.lukiiy.lysten.client.HurtColorSync;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Common {
    public static final String MOD_ID = "lysten";
    public static final String MOD_NAME = "Lysten";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);
    public static final Config CONFIG = new Config(MOD_ID, MOD_NAME + "!");
    public static HurtColorSync overlay;

    public static Config.Key<Boolean> screenBobbing = CONFIG.key("screenBobbing", true);
    public static Config.Key<Boolean> invBlur = CONFIG.key("invBlur", true);
    public static Config.Key<Boolean> dropBobbing = CONFIG.key("dropBobbing", true);
    public static Config.Key<ItemRenderStyle> itemStyle = CONFIG.key("itemStyle", ItemRenderStyle.VANILLA);
    public static Config.Key<Boolean> itemDropShadow = CONFIG.key("itemDropShadow", true);
    public static Config.Key<Integer> maxChatHistory = CONFIG.key("maxChatHistory", 512).setUnreloadable();
    public static Config.Key<Integer> subtitlesBgColor = CONFIG.key("subtitlesBgColor", 0);
    public static Config.Key<Boolean> subtitleArrows = CONFIG.key("subtitleArrows", true);
    public static Config.Key<Integer> hitColor = CONFIG.key("hitColor", 0);
    public static Config.Key<String> containerExtra = CONFIG.key("containerExtra", "<3");
    public static Config.Key<Boolean> renderOwnNametag = CONFIG.key("renderOwnNametag", false);
    public static Config.Key<Boolean> renderStuckArtifacts = CONFIG.key("renderStuckArtifacts", true);
    public static Config.Key<Boolean> tutorialToasts = CONFIG.key("tutorialToasts", true);
    public static Config.Key<Boolean> arrowCount = CONFIG.key("arrowCount", true);
    public static Config.Key<Float> titleScale = CONFIG.key("titleScale", 1f);
    public static Config.Key<Float> subtitleScale = CONFIG.key("subtitleScale", 1f);
    public static Config.Key<Boolean> nametagShadow = CONFIG.key("nametagShadow", false);
    public static Config.Key<Integer> nametagBg = CONFIG.key("nametagBg", 0);
    public static Config.Key<Boolean> uiSeeThrough = CONFIG.key("uiSeeThrough", true);
    public static Config.Key<Boolean> armorHitTint = CONFIG.key("armorHitTint", false);
    public static Config.Key<Boolean> chatShadow = CONFIG.key("chatShadow", true);
    public static Config.Key<Boolean> blockOutlineFull = CONFIG.key("blockOutlineFull", false);
    public static Config.Key<Integer> blockOutlineColor = CONFIG.key("blockOutlineColor", 0);
    public static Config.Key<DeathAnimationStyle> deathAnimStyle = CONFIG.key("deathAnimStyle", DeathAnimationStyle.VANILLA);
    public static Config.Key<ParticleRenderStyle> particleRenderStyle = CONFIG.key("particleStyle", ParticleRenderStyle.VANILLA);
    public static Config.Key<Boolean> cleanerHitboxes = CONFIG.key("cleanerHitboxes", false);
    public static Config.Key<Boolean> lighterBlockParticles = CONFIG.key("lighterBlockParticles", true);
    public static Config.Key<Boolean> filteredFireLayer = CONFIG.key("filteredFireLayer", true);
    public static Config.Key<Boolean> hideCloseBobbers = CONFIG.key("hideCloseBobbers", true);
    public static Config.Key<Boolean> survivalTestHurt = CONFIG.key("survivalTestHurt", false);
    public static Config.Key<Boolean> cleanerDebugMenu = CONFIG.key("cleanerDebugMenu", false);
    public static Config.Key<Boolean> playerlessSubtitles = CONFIG.key("playerlessSubtitles", false);
    public static Config.Key<Boolean> envlessSubtitles = CONFIG.key("envlessSubtitles", false);
    public static Config.Key<Boolean> containerExtraPause = CONFIG.key("containerExtraPause", true);
    public static Config.Key<Boolean> renderNamesInF1 = CONFIG.key("unhideGuiRenderNames", false);
    public static Config.Key<Boolean> renderHandInF1 = CONFIG.key("unhideGuiHands", false);
    public static Config.Key<Boolean> capeHitTint = CONFIG.key("capeHitTint", false);
    public static Config.Key<Boolean> forceOffhand = CONFIG.key("forceOffhand", false);
    public static Config.Key<Boolean> forceLocalShadow = CONFIG.key("forceLocalShadow", false);
    public static Config.Key<Boolean> pauseBtn = CONFIG.key("pauseBtn", false);

    public static Component parseText(String input) {
        try {
            return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(input)).getOrThrow();
        } catch (Exception e) {
            return Component.literal(input);
        }
    }

    public enum ItemRenderStyle {
        VANILLA,
        FLATTEN,
        BILLBOARD,
        FACE_CAMERA
    }

    public enum DeathAnimationStyle {
        VANILLA,
        NONE,
        FALLBACK,
        INVISIBLE
    }

    public enum ParticleRenderStyle {
        VANILLA,
        FACE_CAMERA
    }
}