package com.tounsiguide.businessservice;

import com.tounsiguide.businessservice.audit.AuditAction;
import com.tounsiguide.businessservice.audit.AuditEntryRepository;
import com.tounsiguide.businessservice.client.CommunityClient;
import com.tounsiguide.businessservice.client.IdentityClient;
import com.tounsiguide.businessservice.client.LocationClient;
import com.tounsiguide.businessservice.common.error.DependencyUnavailableException;
import com.tounsiguide.businessservice.common.security.InternalTokenFilter;
import com.tounsiguide.businessservice.page.BusinessPageRepository;
import com.tounsiguide.businessservice.page.PageMemberRepository;
import com.tounsiguide.businessservice.rating.PageRatingRepository;
import com.tounsiguide.businessservice.request.VerificationRequestRepository;
import com.tounsiguide.businessservice.wall.WallVisibilityOverrideRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.tounsiguide.businessservice.TestData.location;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Page branding (PUT /{id}/branding), "Mes pages" (GET /mine), the page figures (GET /{id}/stats) and the full
 * history (GET /{id}/wall/history?all=true), over HTTP on H2 with the other services mocked.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:business_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "tounsiguide.security.internal-token=" + BusinessFlowIntegrationTest.TOKEN
})
class BrandingAndDashboardIntegrationTest {

    private static final String TOKEN = BusinessFlowIntegrationTest.TOKEN;
    private static final long LOCATION = 14L;

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private InternalTokenFilter internalTokenFilter;
    @Autowired
    private VerificationRequestRepository requests;
    @Autowired
    private BusinessPageRepository pages;
    @Autowired
    private PageMemberRepository members;
    @Autowired
    private WallVisibilityOverrideRepository overrides;
    @Autowired
    private AuditEntryRepository audit;
    @Autowired
    private PageRatingRepository ratings;

    @MockitoBean
    private LocationClient locationClient;
    @MockitoBean
    private CommunityClient communityClient;
    @MockitoBean
    private IdentityClient identityClient;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        audit.deleteAll();
        overrides.deleteAll();
        ratings.deleteAll();
        members.deleteAll();
        pages.deleteAll();
        requests.deleteAll();
        reset(locationClient, communityClient, identityClient);
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).addFilters(internalTokenFilter).build();
        when(locationClient.findLocation(LOCATION)).thenReturn(Optional.of(location(LOCATION)));
        when(locationClient.findLocations(anyCollection())).thenReturn(Map.of(LOCATION, location(LOCATION)));
    }

    private static MockHttpServletRequestBuilder as(MockHttpServletRequestBuilder request, String id, String name,
                                                    String roles) {
        return request.header(InternalTokenFilter.HEADER, TOKEN)
                .header("X-User-Id", id)
                .header("X-User-Name", URLEncoder.encode(name, StandardCharsets.UTF_8))
                .header("X-User-Roles", roles);
    }

    /** The approved requester, owner of the page. */
    private static MockHttpServletRequestBuilder owner(MockHttpServletRequestBuilder request) {
        return as(request, "user-1", "Sarra Ben Ali", "MEMBER,BUSINESS_REP");
    }

    private static MockHttpServletRequestBuilder other(MockHttpServletRequestBuilder request) {
        return as(request, "user-2", "Karim", "MEMBER,BUSINESS_REP");
    }

    private static MockHttpServletRequestBuilder admin(MockHttpServletRequestBuilder request) {
        return as(request, "admin-1", "Admin", "MEMBER,ADMIN");
    }

    private static MockHttpServletRequestBuilder visitor(MockHttpServletRequestBuilder request) {
        return request.header(InternalTokenFilter.HEADER, TOKEN);
    }

    private static long id(MvcResult result, String field) throws Exception {
        Matcher matcher = Pattern.compile("\"" + field + "\":(\\d+)").matcher(result.getResponse().getContentAsString());
        assertThat(matcher.find()).as(field).isTrue();
        return Long.parseLong(matcher.group(1));
    }

    private long approvedPage() throws Exception {
        MvcResult request = mvc.perform(owner(post("/api/v1/business-pages/requests"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"locationId\":14,\"proposedName\":\"Café des Délices\",\"evidence\":\"Registre n° 123\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        MvcResult approved = mvc.perform(admin(post("/api/v1/business-pages/requests/" + id(request, "id") + "/approve")))
                .andExpect(status().isOk())
                .andReturn();
        return id(approved, "pageId");
    }

    private static String branding(String logo, String cover, String background, String theme, String bg, String tagline) {
        return """
                {"logoMediaId":%s,"coverMediaId":%s,"backgroundMediaId":%s,"themeColor":%s,"backgroundColor":%s,"tagline":%s}
                """.formatted(json(logo), json(cover), json(background), json(theme), json(bg), json(tagline));
    }

    private static String json(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    // ----------------------------------------------------------------- branding

    @Test
    void theOwnerCustomizesThePageAndEveryoneSeesIt() throws Exception {
        long pageId = approvedPage();
        String logo = UUID.randomUUID().toString();
        String cover = UUID.randomUUID().toString();

        mvc.perform(owner(put("/api/v1/business-pages/" + pageId + "/branding")).contentType(MediaType.APPLICATION_JSON)
                        .content(branding(logo, cover, null, "#1a7f5a", "#fdf6e3", "  Le meilleur thé à la menthe  ")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logoUrl").value("/api/v1/media/" + logo + "/file"))
                .andExpect(jsonPath("$.coverUrl").value("/api/v1/media/" + cover + "/file"))
                .andExpect(jsonPath("$.backgroundUrl").value(nullValue()))
                .andExpect(jsonPath("$.themeColor").value("#1A7F5A"))
                .andExpect(jsonPath("$.backgroundColor").value("#FDF6E3"))
                .andExpect(jsonPath("$.tagline").value("Le meilleur thé à la menthe"))
                .andExpect(jsonPath("$.name").value("Café des Délices"));

        mvc.perform(visitor(get("/api/v1/business-pages/" + pageId)))
                .andExpect(jsonPath("$.logoUrl").value("/api/v1/media/" + logo + "/file"))
                .andExpect(jsonPath("$.tagline").value("Le meilleur thé à la menthe"));
        when(locationClient.findLocations(anyCollection())).thenReturn(Map.of());
        mvc.perform(visitor(get("/api/v1/business-pages")))
                .andExpect(jsonPath("$.content[0].logoUrl").value("/api/v1/media/" + logo + "/file"));

        assertThat(audit.findAll()).extracting(e -> e.getAction()).contains(AuditAction.PAGE_BRANDING_UPDATED);
    }

    @Test
    void nullOrEmptyValuesClearTheBranding() throws Exception {
        long pageId = approvedPage();
        mvc.perform(owner(put("/api/v1/business-pages/" + pageId + "/branding")).contentType(MediaType.APPLICATION_JSON)
                        .content(branding(UUID.randomUUID().toString(), null, null, "#123456", null, "Slogan")))
                .andExpect(status().isOk());

        mvc.perform(owner(put("/api/v1/business-pages/" + pageId + "/branding")).contentType(MediaType.APPLICATION_JSON)
                        .content(branding("", null, null, "", null, "   ")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logoUrl").value(nullValue()))
                .andExpect(jsonPath("$.themeColor").value(nullValue()))
                .andExpect(jsonPath("$.tagline").value(nullValue()));
    }

    @Test
    void anAdministratorMayCustomizeButAnotherRepresentativeMayNot() throws Exception {
        long pageId = approvedPage();

        mvc.perform(admin(put("/api/v1/business-pages/" + pageId + "/branding")).contentType(MediaType.APPLICATION_JSON)
                        .content(branding(null, null, null, "#000000", null, null)))
                .andExpect(status().isOk());
        mvc.perform(other(put("/api/v1/business-pages/" + pageId + "/branding")).contentType(MediaType.APPLICATION_JSON)
                        .content(branding(null, null, null, "#000000", null, null)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mvc.perform(visitor(put("/api/v1/business-pages/" + pageId + "/branding")).contentType(MediaType.APPLICATION_JSON)
                        .content(branding(null, null, null, null, null, null)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void theBrandingIsValidated() throws Exception {
        long pageId = approvedPage();

        mvc.perform(owner(put("/api/v1/business-pages/" + pageId + "/branding")).contentType(MediaType.APPLICATION_JSON)
                        .content(branding("not-a-uuid", null, null, "red", "#12345", "a".repeat(161))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.logoMediaId").value("Identifiant d'image invalide"))
                .andExpect(jsonPath("$.details.themeColor").value("Couleur invalide (format #RRGGBB)"))
                .andExpect(jsonPath("$.details.backgroundColor").exists())
                .andExpect(jsonPath("$.details.tagline").value("160 caractères au maximum"));
    }

    @Test
    void theBrandingOfAnUnknownPageIs404() throws Exception {
        mvc.perform(owner(put("/api/v1/business-pages/999/branding")).contentType(MediaType.APPLICATION_JSON)
                        .content(branding(null, null, null, null, null, null)))
                .andExpect(status().isNotFound());
    }

    // ----------------------------------------------------------------- mine

    @Test
    void mineListsThePagesOfTheCallerWithTheirRole() throws Exception {
        long pageId = approvedPage();

        mvc.perform(owner(get("/api/v1/business-pages/mine")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(pageId))
                .andExpect(jsonPath("$[0].memberRole").value("OWNER"))
                .andExpect(jsonPath("$[0].member").value(true))
                .andExpect(jsonPath("$[0].location.city").value("Sidi Bou Saïd"));
        mvc.perform(other(get("/api/v1/business-pages/mine")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mvc.perform(visitor(get("/api/v1/business-pages/mine"))).andExpect(status().isUnauthorized());
    }

    @Test
    void mineStillAnswersWhenTheLocationServiceIsDown() throws Exception {
        approvedPage();
        when(locationClient.findLocations(anyCollection())).thenThrow(new DependencyUnavailableException(
                "LOCATION_SERVICE_UNAVAILABLE", "Le service des lieux est temporairement indisponible", null));

        mvc.perform(owner(get("/api/v1/business-pages/mine")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].location").value(nullValue()));
    }

    // ----------------------------------------------------------------- stats and history

    @Test
    void statsGiveTheKeyFiguresToMembersAndAdministrators() throws Exception {
        long pageId = approvedPage();
        when(locationClient.confirmedPostIds(LOCATION)).thenReturn(List.of(5L, 7L, 9L));
        mvc.perform(owner(post("/api/v1/business-pages/" + pageId + "/wall/7/hide")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Hors sujet\"}"))
                .andExpect(status().isOk());
        mvc.perform(other(put("/api/v1/business-pages/" + pageId + "/rating")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stars\":4}"))
                .andExpect(status().isOk());

        mvc.perform(owner(get("/api/v1/business-pages/" + pageId + "/stats")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageId").value(pageId))
                .andExpect(jsonPath("$.ratingAverage").value(4.0))
                .andExpect(jsonPath("$.ratingCount").value(1))
                .andExpect(jsonPath("$.ratingDistribution[3]").value(1))
                .andExpect(jsonPath("$.wallPostCount").value(2))
                .andExpect(jsonPath("$.hiddenPostCount").value(1))
                .andExpect(jsonPath("$.memberCount").value(1))
                .andExpect(jsonPath("$.lastUpdatedAt").exists())
                .andExpect(jsonPath("$.lastActivityAt").exists());
        mvc.perform(admin(get("/api/v1/business-pages/" + pageId + "/stats"))).andExpect(status().isOk());
        mvc.perform(other(get("/api/v1/business-pages/" + pageId + "/stats"))).andExpect(status().isForbidden());
        mvc.perform(visitor(get("/api/v1/business-pages/" + pageId + "/stats"))).andExpect(status().isUnauthorized());
    }

    @Test
    void statsLeaveTheWallCountEmptyWhenTheLocationServiceIsDown() throws Exception {
        long pageId = approvedPage();
        when(locationClient.confirmedPostIds(LOCATION)).thenThrow(new DependencyUnavailableException(
                "LOCATION_SERVICE_UNAVAILABLE", "Le service des lieux est temporairement indisponible", null));

        mvc.perform(owner(get("/api/v1/business-pages/" + pageId + "/stats")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wallPostCount").value(nullValue()))
                .andExpect(jsonPath("$.hiddenPostCount").value(0))
                .andExpect(jsonPath("$.ratingAverage").value(nullValue()));
    }

    @Test
    void theFullHistoryListsEveryActionOnThePage() throws Exception {
        long pageId = approvedPage();
        mvc.perform(owner(put("/api/v1/business-pages/" + pageId + "/branding")).contentType(MediaType.APPLICATION_JSON)
                        .content(branding(null, null, null, "#123456", null, null)))
                .andExpect(status().isOk());

        mvc.perform(owner(get("/api/v1/business-pages/" + pageId + "/wall/history").param("all", "true")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].action").value("PAGE_BRANDING_UPDATED"))
                .andExpect(jsonPath("$.content[1].action").value("REQUEST_APPROVED"));
        mvc.perform(owner(get("/api/v1/business-pages/" + pageId + "/wall/history")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(other(get("/api/v1/business-pages/" + pageId + "/wall/history").param("all", "true")))
                .andExpect(status().isForbidden());
    }
}
