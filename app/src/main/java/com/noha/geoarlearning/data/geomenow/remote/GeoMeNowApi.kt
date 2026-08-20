package com.noha.geoarlearning.data.geomenow.remote

import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatActionRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatMessage
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSendAccepted
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSession
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSummary
import com.noha.geoarlearning.domain.geomenow.model.ai.CreateGeoChatSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.SendGeoChatMessageRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestion
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.ArEligibility
import com.noha.geoarlearning.domain.geomenow.model.ar.ArHistoryItem
import com.noha.geoarlearning.domain.geomenow.model.ar.ArOverlaysResult
import com.noha.geoarlearning.domain.geomenow.model.ar.ArReadiness
import com.noha.geoarlearning.domain.geomenow.model.ar.ArSession
import com.noha.geoarlearning.domain.geomenow.model.ar.CreateArSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.EndArSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanProgress
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.AuthTokens
import com.noha.geoarlearning.domain.geomenow.model.auth.Authentication
import com.noha.geoarlearning.domain.geomenow.model.auth.DeleteAccountRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.ForgotPasswordRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.LoginRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.LogoutRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthProvider
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.RefreshTokenRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.RegisterRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.ResetPasswordRequest
import com.noha.geoarlearning.domain.geomenow.model.common.MessageResponse
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.content.FaqItem
import com.noha.geoarlearning.domain.geomenow.model.content.LegalDocument
import com.noha.geoarlearning.domain.geomenow.model.content.OnboardingContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportHelpContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportPrivacyContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportTicket
import com.noha.geoarlearning.domain.geomenow.model.content.SupportTicketRequest
import com.noha.geoarlearning.domain.geomenow.model.home.HistoryEventRequest
import com.noha.geoarlearning.domain.geomenow.model.home.HomeFeed
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.CreateConversationRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.MarkReadRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.Message
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageAttachment
import com.noha.geoarlearning.domain.geomenow.model.messaging.SendMessageRequest
import com.noha.geoarlearning.domain.geomenow.model.notification.AppNotification
import com.noha.geoarlearning.domain.geomenow.model.notification.NotificationUnreadCount
import com.noha.geoarlearning.domain.geomenow.model.notification.RegisterDeviceTokenRequest
import com.noha.geoarlearning.domain.geomenow.model.notification.UnregisterDeviceTokenRequest
import com.noha.geoarlearning.domain.geomenow.model.property.MatchCount
import com.noha.geoarlearning.domain.geomenow.model.property.NearbyPropertiesResult
import com.noha.geoarlearning.domain.geomenow.model.property.NeighborhoodPoi
import com.noha.geoarlearning.domain.geomenow.model.property.DiscoverySettings
import com.noha.geoarlearning.domain.geomenow.model.property.AreaOption
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyPreview
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyShareLink
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyTypeOption
import com.noha.geoarlearning.domain.geomenow.model.routing.DirectionsRequest
import com.noha.geoarlearning.domain.geomenow.model.routing.NavigationRoute
import com.noha.geoarlearning.domain.geomenow.model.routing.TravelEstimate
import com.noha.geoarlearning.domain.geomenow.model.saved.SavePropertyResult
import com.noha.geoarlearning.domain.geomenow.model.search.CreateSavedSearchRequest
import com.noha.geoarlearning.domain.geomenow.model.search.RecentSearch
import com.noha.geoarlearning.domain.geomenow.model.search.SavedSearch
import com.noha.geoarlearning.domain.geomenow.model.search.SearchFilter
import com.noha.geoarlearning.domain.geomenow.model.user.AvatarUploadResult
import com.noha.geoarlearning.domain.geomenow.model.user.DevicePermissions
import com.noha.geoarlearning.domain.geomenow.model.user.UpdateUserRequest
import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.model.viewing.Appointment
import com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentResult
import com.noha.geoarlearning.domain.geomenow.model.viewing.CreateAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.RescheduleAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.UpcomingViewingCard
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingAvailability

/**
 * Backend contract for GeoMeNow.
 *
 * Production implementation: [com.noha.geoarlearning.data.geomenow.datasource.BaangolDataSource].
 */
interface GeoMeNowApi {

    // Auth
    suspend fun register(request: RegisterRequest): ApiResult<Authentication>
    suspend fun login(request: LoginRequest): ApiResult<Authentication>
    suspend fun oauth(provider: OAuthProvider, request: OAuthRequest): ApiResult<Authentication>
    suspend fun refreshToken(request: RefreshTokenRequest): ApiResult<AuthTokens>
    suspend fun logout(request: LogoutRequest): ApiResult<Unit>
    suspend fun forgotPassword(request: ForgotPasswordRequest): ApiResult<MessageResponse>
    suspend fun resetPassword(request: ResetPasswordRequest): ApiResult<Authentication>

    // Me / profile
    suspend fun getMe(): ApiResult<User>
    suspend fun updateMe(request: UpdateUserRequest): ApiResult<User>
    suspend fun uploadAvatar(
        fileName: String,
        bytes: ByteArray,
        mimeType: String?
    ): ApiResult<User>
    suspend fun removeAvatar(): ApiResult<User>
    suspend fun exportMyData(): ApiResult<String>
    suspend fun deleteAccount(request: DeleteAccountRequest): ApiResult<MessageResponse>
    suspend fun getPreferences(): ApiResult<UserPreferences>
    suspend fun updatePreferences(preferences: UserPreferences): ApiResult<UserPreferences>
    suspend fun postDevicePermissions(permissions: DevicePermissions): ApiResult<Unit>
    suspend fun getHistory(cursor: String? = null, limit: Int = 20): ApiResult<PaginatedResponse<PropertySummary>>
    suspend fun postHistory(request: HistoryEventRequest): ApiResult<Unit>
    suspend fun getArHistory(cursor: String? = null, limit: Int = 20): ApiResult<PaginatedResponse<ArHistoryItem>>
    suspend fun getSavedProperties(cursor: String? = null, limit: Int = 20): ApiResult<PaginatedResponse<PropertySummary>>
    suspend fun saveProperty(propertyId: String): ApiResult<SavePropertyResult>
    suspend fun unsaveProperty(propertyId: String): ApiResult<Unit>

    // Home
    suspend fun getHomeFeed(lat: Double, lng: Double, mode: String? = null): ApiResult<HomeFeed>

    // Properties
    suspend fun getDiscoverySettings(): ApiResult<DiscoverySettings>
    suspend fun getPropertyTypes(): ApiResult<List<PropertyTypeOption>>
    suspend fun getAreas(): ApiResult<List<AreaOption>>
    suspend fun searchProperties(filter: SearchFilter, cursor: String? = null, limit: Int = 20): ApiResult<PaginatedResponse<PropertySummary>>
    suspend fun getNearbyProperties(lat: Double, lng: Double, radiusMeters: Int = 3000, limit: Int = 20): ApiResult<NearbyPropertiesResult>
    suspend fun getMatchCount(
        lat: Double? = null,
        lng: Double? = null,
        filter: SearchFilter? = null
    ): ApiResult<MatchCount>
    suspend fun getProperty(propertyId: String, lat: Double? = null, lng: Double? = null): ApiResult<Property>
    suspend fun getPropertyPreview(propertyId: String, lat: Double? = null, lng: Double? = null): ApiResult<PropertyPreview>
    suspend fun getNearbyPois(propertyId: String): ApiResult<List<NeighborhoodPoi>>
    suspend fun getRelatedProperties(propertyId: String, cursor: String? = null, limit: Int = 10): ApiResult<PaginatedResponse<PropertySummary>>
    suspend fun createShareLink(propertyId: String): ApiResult<PropertyShareLink>
    suspend fun getViewingAvailability(
        propertyId: String,
        from: String? = null,
        to: String? = null,
        durationMinutes: Int? = null
    ): ApiResult<ViewingAvailability>

    // Searches
    suspend fun getRecentSearches(): ApiResult<List<RecentSearch>>
    suspend fun getSavedSearches(): ApiResult<List<SavedSearch>>
    suspend fun createSavedSearch(request: CreateSavedSearchRequest): ApiResult<SavedSearch>
    suspend fun deleteSavedSearch(searchId: String): ApiResult<Unit>

    // AR
    suspend fun getArReadiness(lat: Double, lng: Double): ApiResult<ArReadiness>
    suspend fun createArSession(request: CreateArSessionRequest): ApiResult<ArSession>
    suspend fun endArSession(sessionId: String, request: EndArSessionRequest): ApiResult<ArSession>
    suspend fun getArProperties(sessionId: String, lat: Double, lng: Double, radiusMeters: Int = 500): ApiResult<ArOverlaysResult>
    suspend fun getArEligibility(propertyId: String, lat: Double, lng: Double): ApiResult<ArEligibility>
    suspend fun postVpsScan(request: VpsScanRequest): ApiResult<VpsScanProgress>

    // Routing
    suspend fun getTravelEstimate(originLat: Double, originLng: Double, propertyId: String): ApiResult<TravelEstimate>
    suspend fun getDirections(request: DirectionsRequest): ApiResult<NavigationRoute>

    // Messaging
    suspend fun getConversations(
        cursor: String? = null,
        query: String? = null,
        inbox: String? = null
    ): ApiResult<PaginatedResponse<Conversation>>
    suspend fun getConversation(conversationId: String): ApiResult<Conversation>
    suspend fun createConversation(request: CreateConversationRequest): ApiResult<Conversation>
    suspend fun getMessages(conversationId: String, cursor: String? = null): ApiResult<PaginatedResponse<Message>>
    suspend fun sendMessage(conversationId: String, request: SendMessageRequest): ApiResult<Message>
    suspend fun uploadAttachment(
        conversationId: String,
        fileName: String,
        bytes: ByteArray? = null,
        mimeType: String? = null
    ): ApiResult<MessageAttachment>
    suspend fun markConversationRead(conversationId: String, request: MarkReadRequest): ApiResult<Unit>

    // AI
    suspend fun getGeoChatSummary(): ApiResult<GeoChatSummary>
    suspend fun createGeoChatSession(request: CreateGeoChatSessionRequest): ApiResult<GeoChatSession>
    suspend fun sendGeoChatMessage(sessionId: String, request: SendGeoChatMessageRequest): ApiResult<GeoChatSendAccepted>
    suspend fun getGeoChatMessages(sessionId: String, cursor: String? = null): ApiResult<PaginatedResponse<GeoChatMessage>>
    suspend fun postGeoChatAction(sessionId: String, request: GeoChatActionRequest): ApiResult<Map<String, Any?>>
    suspend fun getViewingNoteSuggestion(request: ViewingNoteSuggestionRequest): ApiResult<ViewingNoteSuggestion>

    // Viewings
    suspend fun createViewing(request: CreateAppointmentRequest): ApiResult<Appointment>
    suspend fun getUpcomingViewings(limit: Int = 10): ApiResult<List<UpcomingViewingCard>>
    suspend fun getViewing(viewingId: String): ApiResult<Appointment>
    suspend fun rescheduleViewing(viewingId: String, request: RescheduleAppointmentRequest): ApiResult<Appointment>
    suspend fun cancelViewing(viewingId: String, request: CancelAppointmentRequest): ApiResult<CancelAppointmentResult>
    suspend fun patchViewingStatus(viewingId: String, status: String): ApiResult<Appointment>

    // Agents / content / support / notifications
    suspend fun getAgent(agentId: String): ApiResult<Agent>
    suspend fun getFaqs(): ApiResult<List<FaqItem>>
    suspend fun getLegalDocument(doc: String): ApiResult<LegalDocument>
    suspend fun getSupportPrivacy(): ApiResult<SupportPrivacyContent>
    suspend fun getSupportHelp(): ApiResult<SupportHelpContent>
    suspend fun getOnboardingContent(): ApiResult<OnboardingContent>
    suspend fun createSupportTicket(request: SupportTicketRequest): ApiResult<SupportTicket>
    suspend fun getNotifications(cursor: String? = null): ApiResult<PaginatedResponse<AppNotification>>
    suspend fun getNotificationUnreadCount(): ApiResult<NotificationUnreadCount>
    suspend fun markAllNotificationsRead(): ApiResult<Unit>
    suspend fun markNotificationRead(notificationId: String): ApiResult<Unit>
    suspend fun registerDeviceToken(request: RegisterDeviceTokenRequest): ApiResult<Unit>
    suspend fun unregisterDeviceToken(request: UnregisterDeviceTokenRequest): ApiResult<Unit>
}
