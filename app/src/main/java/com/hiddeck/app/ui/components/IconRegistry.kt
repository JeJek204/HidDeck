package com.hiddeck.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Window
import androidx.compose.ui.graphics.vector.ImageVector

object IconRegistry {
    val all: List<Pair<String, ImageVector>> = listOf(
        "mouse" to Icons.Rounded.Mouse,
        "tv" to Icons.Rounded.Tv,
        "media" to Icons.Rounded.PlayArrow,
        "computer" to Icons.Rounded.Computer,
        "keyboard" to Icons.Rounded.Keyboard,
        "tune" to Icons.Rounded.Tune,
        "gamepad" to Icons.Rounded.SportsEsports,
        "star" to Icons.Rounded.Star,
        "bolt" to Icons.Rounded.Bolt,
        "power" to Icons.Rounded.PowerSettingsNew,
        "menu" to Icons.Rounded.Menu,
        "search" to Icons.Rounded.Search,
        "home" to Icons.Rounded.Home,
        "arrow_back" to Icons.AutoMirrored.Rounded.ArrowBack,
        "arrow_forward" to Icons.AutoMirrored.Rounded.ArrowForward,
        "volume_up" to Icons.AutoMirrored.Rounded.VolumeUp,
        "volume_down" to Icons.AutoMirrored.Rounded.VolumeDown,
        "volume_off" to Icons.AutoMirrored.Rounded.VolumeOff,
        "play_pause" to Icons.Rounded.PlayArrow,
        "skip_next" to Icons.Rounded.SkipNext,
        "skip_previous" to Icons.Rounded.SkipPrevious,
        "fast_forward" to Icons.Rounded.FastForward,
        "fast_rewind" to Icons.Rounded.FastRewind,
        "stop" to Icons.Rounded.Stop,
        "fullscreen" to Icons.Rounded.Fullscreen,
        "subtitles" to Icons.Rounded.Subtitles,
        "replay_5" to Icons.Rounded.Replay5,
        "forward_5" to Icons.Rounded.Forward5,
        "brightness_low" to Icons.Rounded.BrightnessLow,
        "brightness_high" to Icons.Rounded.BrightnessHigh,
        "backspace" to Icons.AutoMirrored.Rounded.Backspace,
        "enter" to Icons.AutoMirrored.Rounded.KeyboardReturn,
        "close" to Icons.Rounded.Close,
        "window" to Icons.Rounded.Window,
        "apps" to Icons.Rounded.Apps,
        "refresh" to Icons.Rounded.Refresh,
        "mic" to Icons.Rounded.Mic,
        "touch" to Icons.Rounded.TouchApp,
        "settings" to Icons.Rounded.Settings
    )

    private val map = all.toMap()

    fun get(name: String?): ImageVector? = name?.let { map[it] }
}
