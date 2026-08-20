package com.noha.geomenow.navigation

/**
 * Route catalog for GeoMeNow — aligned with Figma screen inventory.
 *
 * Graphs:
 * - [ROOT] → onboarding | auth | setup | main
 * - [MAIN] nested tab graphs + stack overlays
 * - Modal: dialogs + schedule flow
 */
object GeoMeNowRoutes {

    // ── Root graphs ──────────────────────────────────────────────
    const val ONBOARDING_GRAPH = "onboarding"
    const val AUTH_GRAPH = "auth"
    const val SETUP_GRAPH = "setup"
    const val LOCATION_GATE = "location_gate"
    const val MAIN_GRAPH = "main"
    const val CORPORATE_GRAPH = "corporate"
    const val CORPORATE_HOME = "corporate/home"
    const val CORPORATE_LISTING_EDIT = "corporate/listing/{propertyId}"
    fun corporateListing(propertyId: String) = "corporate/listing/$propertyId"
    const val NOTIFICATIONS = "notifications"

    // ── Onboarding ───────────────────────────────────────────────
    const val ONBOARDING_STEP_1 = "onboarding/1"
    const val ONBOARDING_STEP_2 = "onboarding/2"
    const val ONBOARDING_STEP_3 = "onboarding/3"
    const val ONBOARDING_STEP_4 = "onboarding/4"

    // ── Auth ─────────────────────────────────────────────────────
    const val SIGN_IN = "auth/sign_in"
    const val CREATE_ACCOUNT = "auth/create_account"
    const val FORGOT_PASSWORD = "auth/forgot_password"
    const val RESET_PASSWORD = "auth/reset_password/{email}"
    fun resetPassword(email: String) =
        "auth/reset_password/${android.net.Uri.encode(email)}"

    // ── Post-auth setup ──────────────────────────────────────────
    const val PERSONALIZATION_STEP_1 = "setup/personalization/1"
    const val PERSONALIZATION_BUDGET = "setup/personalization/budget"
    const val PERSONALIZATION_STEP_3 = "setup/personalization/3"
    const val PERMISSION_CAMERA = "setup/permission/camera"
    const val PERMISSION_LOCATION = "setup/permission/location"
    const val PERMISSION_VPS = "setup/permission/vps"
    const val PERMISSION_AR_READY = "setup/permission/ar_ready"

    // ── Main tab graphs (bottom nav destinations) ────────────────
    const val HOME_GRAPH = "main/home"
    const val EXPLORE_GRAPH = "main/explore"
    const val AR_GRAPH = "main/ar"
    const val MESSAGES_GRAPH = "main/messages"
    const val PROFILE_GRAPH = "main/profile"

    const val HOME = "main/home/feed"
    const val EXPLORE = "main/explore/search"
    const val AR_VIEW = "main/ar/view"
    const val MESSAGES = "main/messages/inbox"
    const val PROFILE = "main/profile/me"
    const val PROFILE_EDIT = "main/profile/edit/{kind}"
    const val PROFILE_PRIVACY = "main/profile/privacy"
    const val PROFILE_HELP = "main/profile/help"
    const val PROFILE_CONTACT = "main/profile/contact"
    fun profileEdit(kind: String) = "main/profile/edit/$kind"

    // ── Stack destinations (over main, hide bottom bar) ──────────
    const val PROPERTY_DETAILS = "property/{propertyId}"
    fun propertyDetails(propertyId: String) = "property/$propertyId"

    const val SAVED_PROPERTIES = "saved"
    const val AR_HISTORY = "ar-history"

    const val AGENT_CHAT = "messages/agent/{conversationId}"
    fun agentChat(conversationId: String) = "messages/agent/$conversationId"

    const val AI_CHAT = "messages/ai"

    const val PROPERTY_NAVIGATION = "navigation/{propertyId}"
    fun propertyNavigation(propertyId: String) = "navigation/$propertyId"

    // Schedule viewing steps (modal stack; not a nested graph — start has path args)
    const val SCHEDULE_STEP_1 = "schedule/{propertyId}/1"
    const val SCHEDULE_STEP_2 = "schedule/{propertyId}/2"
    const val SCHEDULE_STEP_3 = "schedule/{propertyId}/3"
    fun scheduleStep1(propertyId: String) = "schedule/$propertyId/1"
    fun scheduleStep2(propertyId: String) = "schedule/$propertyId/2"
    fun scheduleStep3(propertyId: String) = "schedule/$propertyId/3"

    // ── Modal dialogs ────────────────────────────────────────────
    const val VIEWING_CONFIRMATION = "modal/viewing_confirmation/{viewingId}"
    fun viewingConfirmation(viewingId: String) = "modal/viewing_confirmation/$viewingId"

    const val AR_NOT_AVAILABLE = "modal/ar_not_available/{propertyId}"
    fun arNotAvailable(propertyId: String) = "modal/ar_not_available/$propertyId"

    // ── Modal bottom sheets (presented as dialog destinations) ───
    const val AR_PROPERTY_PREVIEW = "sheet/ar_property_preview/{propertyId}"
    fun arPropertyPreview(propertyId: String) = "sheet/ar_property_preview/$propertyId"

    const val PROPERTY_AR_VIEW = "property_ar/{propertyId}"
    fun propertyArView(propertyId: String) = "property_ar/$propertyId"

    const val EXPLORE_FILTERS = "sheet/explore_filters"

    /** Guest tapped Schedule — prompt to sign in. */
    const val SIGN_IN_REQUIRED = "modal/sign_in_required"

    /** Args */
    object Args {
        const val PROPERTY_ID = "propertyId"
        const val CONVERSATION_ID = "conversationId"
        const val VIEWING_ID = "viewingId"
    }
}

/**
 * Deep link URI patterns for GeoMeNow.
 *
 * Custom scheme: `geomenow://…`
 * App links: `https://geomenow.app/…`
 */
object GeoMeNowDeepLinks {
    const val SCHEME = "geomenow"
    const val HOST_APP = "geomenow.app"
    const val HOST_WWW = "www.geomenow.app"

    const val HOME = "geomenow://home"
    const val EXPLORE = "geomenow://explore"
    const val AR = "geomenow://ar"
    const val MESSAGES = "geomenow://messages"
    const val PROFILE = "geomenow://profile"
    const val SIGN_IN = "geomenow://auth/sign_in"
    const val CREATE_ACCOUNT = "geomenow://auth/create_account"
    const val SAVED = "geomenow://saved"
    const val AR_HISTORY = "geomenow://ar-history"
    const val AI_CHAT = "geomenow://messages/ai"

    const val PROPERTY = "geomenow://property/{${GeoMeNowRoutes.Args.PROPERTY_ID}}"
    const val PROPERTY_HTTPS = "https://geomenow.app/property/{${GeoMeNowRoutes.Args.PROPERTY_ID}}"
    const val PROPERTY_HTTPS_WWW = "https://www.geomenow.app/property/{${GeoMeNowRoutes.Args.PROPERTY_ID}}"

    const val AGENT_CHAT = "geomenow://messages/agent/{${GeoMeNowRoutes.Args.CONVERSATION_ID}}"
    const val AGENT_CHAT_HTTPS =
        "https://geomenow.app/messages/agent/{${GeoMeNowRoutes.Args.CONVERSATION_ID}}"

    const val SCHEDULE = "geomenow://schedule/{${GeoMeNowRoutes.Args.PROPERTY_ID}}"
    const val NAVIGATION = "geomenow://navigation/{${GeoMeNowRoutes.Args.PROPERTY_ID}}"
}

/** Bottom-nav tab definitions (order matches Figma: Home · Explore · AR · Messages · Profile). */
enum class GeoMeNowTab(
    val graphRoute: String,
    val startRoute: String,
    val label: String
) {
    Home(GeoMeNowRoutes.HOME_GRAPH, GeoMeNowRoutes.HOME, "Home"),
    Explore(GeoMeNowRoutes.EXPLORE_GRAPH, GeoMeNowRoutes.EXPLORE, "Explore"),
    Ar(GeoMeNowRoutes.AR_GRAPH, GeoMeNowRoutes.AR_VIEW, "AR View"),
    Messages(GeoMeNowRoutes.MESSAGES_GRAPH, GeoMeNowRoutes.MESSAGES, "Messages"),
    Profile(GeoMeNowRoutes.PROFILE_GRAPH, GeoMeNowRoutes.PROFILE, "Profile");

    companion object {
        val graphRoutes: Set<String> = entries.map { it.graphRoute }.toSet()
        val leafRoutes: Set<String> = entries.map { it.startRoute }.toSet()
    }
}
