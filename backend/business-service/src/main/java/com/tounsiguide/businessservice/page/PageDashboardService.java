package com.tounsiguide.businessservice.page;

import com.tounsiguide.businessservice.audit.AuditEntry;
import com.tounsiguide.businessservice.audit.AuditEntryRepository;
import com.tounsiguide.businessservice.client.LocationClient;
import com.tounsiguide.businessservice.client.LocationClient.LocationSnapshot;
import com.tounsiguide.businessservice.common.error.DependencyUnavailableException;
import com.tounsiguide.businessservice.common.security.CurrentUser;
import com.tounsiguide.businessservice.common.security.ForbiddenException;
import com.tounsiguide.businessservice.page.dto.BusinessPageResponse;
import com.tounsiguide.businessservice.page.dto.PageStatsResponse;
import com.tounsiguide.businessservice.rating.RatingDtos.RatingSummary;
import com.tounsiguide.businessservice.rating.RatingService;
import com.tounsiguide.businessservice.wall.WallVisibilityOverride;
import com.tounsiguide.businessservice.wall.WallVisibilityOverrideRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Shortcuts for the page representatives: the pages the caller is a member of ("Mes pages") and the key figures of
 * one page. Only data this service already has is used, plus the Location Service calls the page and the wall
 * already make (each one optional: a service that is down only leaves its figure empty).
 */
@Service
public class PageDashboardService {

    private final BusinessPageRepository pages;
    private final PageMemberRepository members;
    private final PageAccess access;
    private final LocationClient locationClient;
    private final RatingService ratings;
    private final WallVisibilityOverrideRepository overrides;
    private final AuditEntryRepository auditEntries;

    public PageDashboardService(BusinessPageRepository pages, PageMemberRepository members, PageAccess access,
                                LocationClient locationClient, RatingService ratings,
                                WallVisibilityOverrideRepository overrides, AuditEntryRepository auditEntries) {
        this.pages = pages;
        this.members = members;
        this.access = access;
        this.locationClient = locationClient;
        this.ratings = ratings;
        this.overrides = overrides;
        this.auditEntries = auditEntries;
    }

    /** Active pages the caller is a member of, oldest membership first, each with the caller's role. */
    @Transactional(readOnly = true)
    public List<BusinessPageResponse> mine(CurrentUser user) {
        Map<Long, PageRole> roles = new LinkedHashMap<>();
        for (PageMember member : members.findAllByUserIdOrderByAddedAtAsc(user.id())) {
            roles.putIfAbsent(member.getPageId(), member.getRole());
        }
        if (roles.isEmpty()) {
            return List.of();
        }
        Map<Long, BusinessPage> byId = pages.findAllByIdInAndStatus(roles.keySet(), PageStatus.ACTIVE).stream()
                .collect(Collectors.toMap(BusinessPage::getId, Function.identity()));
        List<BusinessPage> active = roles.keySet().stream().map(byId::get).filter(Objects::nonNull).toList();
        if (active.isEmpty()) {
            return List.of();
        }
        Map<Long, LocationSnapshot> locations;
        try {
            locations = locationClient.findLocations(active.stream().map(BusinessPage::getLocationId).toList());
        } catch (DependencyUnavailableException exception) {
            locations = Map.of();
        }
        Map<Long, double[]> stars = ratings.averages(active.stream().map(BusinessPage::getId).toList());
        Map<Long, LocationSnapshot> locationById = locations;
        return active.stream()
                .map(page -> BusinessPageResponse.from(page, locationById.get(page.getLocationId()), roles.get(page.getId()))
                        .withRating(stars.get(page.getId())))
                .toList();
    }

    /** Key figures of one page: page members and administrators (403 otherwise). */
    @Transactional(readOnly = true)
    public PageStatsResponse stats(Long pageId, CurrentUser user) {
        BusinessPage page = access.activePage(pageId);
        if (!user.isAdmin() && !access.isMember(pageId, user)) {
            throw new ForbiddenException("Statistiques réservées aux représentants de la page et aux administrateurs");
        }
        RatingSummary rating = ratings.summary(pageId, null);
        Set<Long> hidden = overrides.findAllByPageIdAndHiddenTrue(pageId).stream()
                .map(WallVisibilityOverride::getPostId)
                .collect(Collectors.toSet());
        Long visible;
        try {
            visible = locationClient.confirmedPostIds(page.getLocationId()).stream()
                    .filter(Objects::nonNull)
                    .distinct()
                    .filter(id -> !hidden.contains(id))
                    .count();
        } catch (DependencyUnavailableException exception) {
            visible = null;
        }
        Instant lastActivity = auditEntries.findFirstByPageIdOrderByCreatedAtDescIdDesc(pageId)
                .map(AuditEntry::getCreatedAt)
                .orElse(null);
        return new PageStatsResponse(pageId, rating.average(), rating.count(), rating.distribution(), visible,
                hidden.size(), members.countByPageId(pageId), page.getUpdatedAt(), lastActivity);
    }
}
