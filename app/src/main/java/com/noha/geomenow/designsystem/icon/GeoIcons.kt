package com.noha.geomenow.designsystem.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Bathtub
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SquareFoot
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Semantic icon catalog mapped from Figma SystemDesign icon sheets
 * (Action / Nav / Input / Real Estate / AR&Maps / Status).
 *
 * Uses Material Icons Extended as the drawable source so screens stay
 * consistent without shipping custom SVG yet. Swap individual vectors later
 * without changing call sites.
 */
object GeoIcons {
    // Navigation (Nav Icons.png)
    val Home: ImageVector get() = Icons.Outlined.Home
    val Explore: ImageVector get() = Icons.Outlined.Explore
    val ArView: ImageVector get() = Icons.Outlined.ViewInAr
    val Messages: ImageVector get() = Icons.Outlined.MailOutline
    val Profile: ImageVector get() = Icons.Outlined.PersonOutline

    // Actions (Action Icons.png)
    val Back: ImageVector get() = Icons.AutoMirrored.Outlined.ArrowBack
    val Forward: ImageVector get() = Icons.AutoMirrored.Outlined.ArrowForward
    val Close: ImageVector get() = Icons.Outlined.Close
    val Check: ImageVector get() = Icons.Outlined.Check
    val Add: ImageVector get() = Icons.Outlined.Add
    val Edit: ImageVector get() = Icons.Outlined.Edit
    val Delete: ImageVector get() = Icons.Outlined.Delete
    val Share: ImageVector get() = Icons.Outlined.Share
    val Filter: ImageVector get() = Icons.Outlined.FilterList
    val Search: ImageVector get() = Icons.Outlined.Search
    val Camera: ImageVector get() = Icons.Outlined.CameraAlt
    val Favorite: ImageVector get() = Icons.Outlined.FavoriteBorder
    val FavoriteFilled: ImageVector get() = Icons.Outlined.Favorite
    val More: ImageVector get() = Icons.Outlined.MoreHoriz
    val Settings: ImageVector get() = Icons.Outlined.Settings
    val Refresh: ImageVector get() = Icons.Outlined.Refresh
    val Logout: ImageVector get() = Icons.AutoMirrored.Outlined.Logout
    val Attach: ImageVector get() = Icons.Outlined.AttachFile
    val Phone: ImageVector get() = Icons.Outlined.Phone
    val Chat: ImageVector get() = Icons.AutoMirrored.Outlined.Chat
    val Send: ImageVector get() = Icons.AutoMirrored.Outlined.Send
    val ChevronRight: ImageVector get() = Icons.AutoMirrored.Outlined.KeyboardArrowRight
    val Budget: ImageVector get() = Icons.Outlined.AttachMoney
    val Handshake: ImageVector get() = Icons.Outlined.Handshake
    val Diamond: ImageVector get() = Icons.Outlined.Diamond
    val Language: ImageVector get() = Icons.Outlined.Language
    val Globe: ImageVector get() = Icons.Outlined.Public
    val Shield: ImageVector get() = Icons.Outlined.Shield
    val Help: ImageVector get() = Icons.AutoMirrored.Outlined.HelpOutline
    val Headset: ImageVector get() = Icons.Outlined.HeadsetMic

    // Input
    val Person: ImageVector get() = Icons.Outlined.Person
    val Lock: ImageVector get() = Icons.Outlined.Lock
    val Key: ImageVector get() = Icons.Outlined.Key
    val Visibility: ImageVector get() = Icons.Outlined.Visibility
    val VisibilityOff: ImageVector get() = Icons.Outlined.VisibilityOff
    val Mic: ImageVector get() = Icons.Outlined.Mic

    // Real estate
    val Bed: ImageVector get() = Icons.Outlined.Bed
    val Bath: ImageVector get() = Icons.Outlined.Bathtub
    val Sqft: ImageVector get() = Icons.Outlined.SquareFoot
    val Apartment: ImageVector get() = Icons.Outlined.Apartment
    val Place: ImageVector get() = Icons.Outlined.Place
    val Location: ImageVector get() = Icons.Outlined.LocationOn
    val Star: ImageVector get() = Icons.Outlined.Star
    val Calendar: ImageVector get() = Icons.Outlined.CalendarMonth
    val Clock: ImageVector get() = Icons.Outlined.AccessTime
    val Hourglass: ImageVector get() = Icons.Outlined.HourglassBottom
    val ChevronLeft: ImageVector get() = Icons.Outlined.ChevronLeft
    val Lightbulb: ImageVector get() = Icons.Outlined.Lightbulb
    val Link: ImageVector get() = Icons.Outlined.Link
    val Videocam: ImageVector get() = Icons.Outlined.Videocam

    // AR & Maps
    val Map: ImageVector get() = Icons.Outlined.Map
    val Navigate: ImageVector get() = Icons.Outlined.Navigation
    val Walk: ImageVector get() = Icons.AutoMirrored.Outlined.DirectionsWalk
    val ViewInAr: ImageVector get() = Icons.Outlined.ViewInAr

    // Status / feedback
    val Success: ImageVector get() = Icons.Outlined.CheckCircle
    val Warning: ImageVector get() = Icons.Outlined.WarningAmber
    val Info: ImageVector get() = Icons.Outlined.Info
    val Notifications: ImageVector get() = Icons.Outlined.Notifications
}
