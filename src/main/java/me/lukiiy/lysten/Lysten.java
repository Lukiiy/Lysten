package me.lukiiy.lysten;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import me.lukiiy.lysten.client.HurtColorSync;
import net.fabricmc.api.ModInitializer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Lysten implements ModInitializer {
    public static final String MOD_ID = "lysten";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Config CONFIG = new Config(MOD_ID, "Lysten!");
    public static HurtColorSync overlay;

    public static Config.Key<Boolean> screenBobbing = Lysten.CONFIG.key("screenBobbing", true);
    public static Config.Key<Boolean> invBlur = Lysten.CONFIG.key("invBlur", true);
    public static Config.Key<Boolean> dropBobbing = Lysten.CONFIG.key("dropBobbing", true);
    public static Config.Key<ItemRenderStyle> itemStyle = Lysten.CONFIG.key("itemStyle", ItemRenderStyle.VANILLA);
    public static Config.Key<Boolean> itemDropShadow = Lysten.CONFIG.key("itemDropShadow", true);
    public static Config.Key<Integer> maxChatHistory = Lysten.CONFIG.key("maxChatHistory", 512).setUnreloadable();
    public static Config.Key<Integer> subtitlesBgColor = Lysten.CONFIG.key("subtitlesBgColor", 0);
    public static Config.Key<Boolean> subtitleArrows = Lysten.CONFIG.key("subtitleArrows", true);
    public static Config.Key<Integer> hitColor = Lysten.CONFIG.key("hitColor", 0);
    public static Config.Key<String> containerExtra = Lysten.CONFIG.key("containerExtra", "<3");
    public static Config.Key<Boolean> renderOwnNametag = Lysten.CONFIG.key("renderOwnNametag", false);
    public static Config.Key<Boolean> renderStuckArtifacts = Lysten.CONFIG.key("renderStuckArtifacts", true);
    public static Config.Key<Boolean> tutorialToasts = Lysten.CONFIG.key("tutorialToasts", true);
    public static Config.Key<Boolean> arrowCount = Lysten.CONFIG.key("arrowCount", true);
    public static Config.Key<Float> titleScale = Lysten.CONFIG.key("titleScale", 1f);
    public static Config.Key<Float> subtitleScale = Lysten.CONFIG.key("subtitleScale", 1f);
    public static Config.Key<Boolean> nametagShadow = Lysten.CONFIG.key("nametagShadow", false);
    public static Config.Key<Integer> nametagBg = Lysten.CONFIG.key("nametagBg", 0);
    public static Config.Key<Boolean> uiSeeThrough = Lysten.CONFIG.key("uiSeeThrough", true);
    public static Config.Key<Boolean> armorHitTint = Lysten.CONFIG.key("armorHitTint", false);
    public static Config.Key<Boolean> chatShadow = Lysten.CONFIG.key("chatShadow", true);
    public static Config.Key<Boolean> blockOutlineFull = Lysten.CONFIG.key("blockOutlineFull", false);
    public static Config.Key<Integer> blockOutlineColor = Lysten.CONFIG.key("blockOutlineColor", 0);
    public static Config.Key<DeathAnimationStyle> deathAnimStyle = Lysten.CONFIG.key("deathAnimStyle", DeathAnimationStyle.VANILLA);
    public static Config.Key<ParticleRenderStyle> particleRenderStyle = Lysten.CONFIG.key("particleStyle", ParticleRenderStyle.VANILLA);
    public static Config.Key<Boolean> cleanerHitboxes = Lysten.CONFIG.key("cleanerHitboxes", false);
    public static Config.Key<Boolean> lighterBlockParticles = Lysten.CONFIG.key("lighterBlockParticles", true);
    public static Config.Key<Boolean> filteredFireLayer = Lysten.CONFIG.key("filteredFireLayer", true);
    public static Config.Key<Boolean> hideCloseBobbers = Lysten.CONFIG.key("hideCloseBobbers", true);
    public static Config.Key<Boolean> survivalTestHurt = Lysten.CONFIG.key("survivalTestHurt", false);
    public static Config.Key<Boolean> cleanerDebugMenu = Lysten.CONFIG.key("cleanerDebugMenu", false);
    public static Config.Key<Boolean> playerlessSubtitles = Lysten.CONFIG.key("playerlessSubtitles", false);
    public static Config.Key<Boolean> envlessSubtitles = Lysten.CONFIG.key("envlessSubtitles", false);
    public static Config.Key<Boolean> containerExtraPause = Lysten.CONFIG.key("containerExtraPause", true);
    public static Config.Key<Boolean> renderNamesInF1 = Lysten.CONFIG.key("unhideGuiRenderNames", false);
    public static Config.Key<Boolean> renderHandInF1 = Lysten.CONFIG.key("unhideGuiHands", false);
    public static Config.Key<Boolean> capeHitTint = Lysten.CONFIG.key("capeHitTint", false);
    public static Config.Key<Boolean> forceOffhand = Lysten.CONFIG.key("forceOffhand", false);
    public static Config.Key<Boolean> forceLocalShadow = Lysten.CONFIG.key("forceLocalShadow", false);

    @Override
    public void onInitialize() {}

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