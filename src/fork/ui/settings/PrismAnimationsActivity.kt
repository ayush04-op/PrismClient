package desu.inugram.ui.settings

import android.view.View
import desu.inugram.InuConfig
import desu.inugram.InuHooks
import org.telegram.messenger.LiteMode
import org.telegram.ui.Cells.TextCheckCell
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter

/**
 * One simple page for motion: a level (Full / Light / Off) and four switches.
 * Everything here is stored in settings that already exist (animation speed, Lite mode flags,
 * navigation animation), so the older detailed pages keep working and stay in sync.
 */
class PrismAnimationsActivity : SettingsPageActivity() {
    private enum class Level(val label: String) { FULL("Full"), LIGHT("Light"), OFF("Off") }

    override fun getTitle(): CharSequence = "Animations"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asHeader("Animation level"))
        items.add(UItem.asButton(BTN_LEVEL, "Level", currentLevel().label))
        items.add(UItem.asShadow("Light is the default: quick, low-effort motion. Off makes every transition instant."))

        items.add(UItem.asHeader("Details"))
        items.add(UItem.asCheck(TOG_STICKERS, "Animated stickers and emoji").setChecked(allOn(STICKER_FLAGS)))
        items.add(UItem.asCheck(TOG_EFFECTS, "Chat effects and particles").setChecked(allOn(EFFECT_FLAGS)))
        items.add(UItem.asCheck(TOG_AUTOPLAY, "Autoplay videos").setChecked(allOn(AUTOPLAY_FLAGS)))
        items.add(UItem.asCheck(TOG_TRANSITIONS, "Smooth transitions").setChecked(InuConfig.M3_NAVIGATION_ANIMATION.value))
        items.add(UItem.asShadow("Changes apply right away. Picking a level resets these switches to match it."))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            BTN_LEVEL -> RadioItemOptions.show(
                this, view, Level.values().map { it.label }, currentLevel().ordinal
            ) { which ->
                applyLevel(Level.values()[which])
                softRebuild()
            }
            TOG_STICKERS -> (view as? TextCheckCell)?.isChecked = toggleFlags(STICKER_FLAGS)
            TOG_EFFECTS -> (view as? TextCheckCell)?.isChecked = toggleFlags(EFFECT_FLAGS)
            TOG_AUTOPLAY -> (view as? TextCheckCell)?.isChecked = toggleFlags(AUTOPLAY_FLAGS)
            TOG_TRANSITIONS -> (view as? TextCheckCell)?.isChecked = InuConfig.M3_NAVIGATION_ANIMATION.toggle()
        }
    }

    private fun currentLevel(): Level {
        val speed = InuConfig.ANIMATION_SPEED.value
        return when {
            speed >= 3f -> Level.OFF
            speed >= 1.2f -> Level.LIGHT
            else -> Level.FULL
        }
    }

    private fun applyLevel(level: Level) {
        when (level) {
            Level.FULL -> {
                InuConfig.ANIMATION_SPEED.value = 1f
                setFlags(STICKER_FLAGS, true)
                setFlags(EFFECT_FLAGS, true)
                setFlags(AUTOPLAY_FLAGS, true)
                InuConfig.M3_NAVIGATION_ANIMATION.value = true
            }
            Level.LIGHT -> {
                InuConfig.ANIMATION_SPEED.value = 1.25f
                setFlags(STICKER_FLAGS, true)
                setFlags(EFFECT_FLAGS, false)
                setFlags(AUTOPLAY_FLAGS, true)
                InuConfig.M3_NAVIGATION_ANIMATION.value = true
            }
            Level.OFF -> {
                InuConfig.ANIMATION_SPEED.value = 9999f
                setFlags(STICKER_FLAGS, false)
                setFlags(EFFECT_FLAGS, false)
                setFlags(AUTOPLAY_FLAGS, false)
                InuConfig.M3_NAVIGATION_ANIMATION.value = false
            }
        }
        InuHooks.syncAnimationSpeed()
    }

    private fun allOn(flags: IntArray): Boolean = flags.all { LiteMode.isEnabledSetting(it) }

    private fun setFlags(flags: IntArray, enabled: Boolean) {
        for (f in flags) LiteMode.toggleFlag(f, enabled)
    }

    private fun toggleFlags(flags: IntArray): Boolean {
        val enable = !allOn(flags)
        setFlags(flags, enable)
        return enable
    }

    companion object {
        private const val BTN_LEVEL = 7401
        private const val TOG_STICKERS = 7402
        private const val TOG_EFFECTS = 7403
        private const val TOG_AUTOPLAY = 7404
        private const val TOG_TRANSITIONS = 7405

        private val STICKER_FLAGS = intArrayOf(
            LiteMode.FLAG_ANIMATED_STICKERS_CHAT,
            LiteMode.FLAG_ANIMATED_STICKERS_KEYBOARD,
            LiteMode.FLAG_ANIMATED_EMOJI_CHAT,
            LiteMode.FLAG_ANIMATED_EMOJI_REACTIONS,
        )
        private val EFFECT_FLAGS = intArrayOf(
            LiteMode.FLAG_PARTICLES,
            LiteMode.FLAG_CHAT_SCALE,
            LiteMode.FLAG_CALLS_ANIMATIONS,
            LiteMode.FLAG_CHAT_SPOILER,
        )
        private val AUTOPLAY_FLAGS = intArrayOf(LiteMode.FLAG_AUTOPLAY_VIDEOS)
    }
}
