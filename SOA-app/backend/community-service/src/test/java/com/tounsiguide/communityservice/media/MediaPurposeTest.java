package com.tounsiguide.communityservice.media;

import com.tounsiguide.communityservice.common.error.GlobalExceptionHandler;
import com.tounsiguide.communityservice.common.security.CurrentUser;
import com.tounsiguide.communityservice.common.security.CurrentUserArgumentResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.unit.DataSize;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Profile pictures and page images: POST /api/v1/media?purpose=… */
@ExtendWith(MockitoExtension.class)
class MediaPurposeTest {

    private static final CurrentUser SARRA = new CurrentUser("user-1", "Sarra", Set.of("MEMBER"));

    @Mock
    private MediaRepository mediaRepository;

    private final InMemoryMediaStorage storage = new InMemoryMediaStorage();
    private final List<Media> rows = new ArrayList<>();

    private MediaService mediaService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mediaService = new MediaService(mediaRepository, storage, DataSize.ofMegabytes(10), DataSize.ofMegabytes(50));
        lenient().when(mediaRepository.save(any(Media.class))).thenAnswer(invocation -> {
            Media media = invocation.getArgument(0);
            rows.add(media);
            return media;
        });
        lenient().when(mediaRepository.findAllById(anyCollection())).thenAnswer(invocation -> {
            Collection<String> ids = invocation.getArgument(0);
            return rows.stream().filter(media -> ids.contains(media.getId())).toList();
        });
        lenient().when(mediaRepository.findById(any())).thenAnswer(invocation ->
                rows.stream().filter(media -> media.getId().equals(invocation.getArgument(0))).findFirst());
        mockMvc = MockMvcBuilders.standaloneSetup(new MediaController(mediaService))
                .setCustomArgumentResolvers(new CurrentUserArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static MockMultipartFile png() {
        return new MockMultipartFile("file", "me.png", "image/png", MediaFormatTest.PNG);
    }

    @Test
    void anAvatarIsStoredWithItsPurpose() throws Exception {
        mockMvc.perform(multipart("/api/v1/media").file(png()).param("purpose", "AVATAR")
                        .header(CurrentUser.ID_HEADER, "user-1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("IMAGE"));

        ArgumentCaptor<Media> saved = ArgumentCaptor.forClass(Media.class);
        verify(mediaRepository).save(saved.capture());
        assertThat(saved.getValue().getPurpose()).isEqualTo(MediaPurpose.AVATAR);
    }

    @Test
    void everyPageImagePurposeIsAccepted() {
        for (MediaPurpose purpose : List.of(MediaPurpose.PAGE_LOGO, MediaPurpose.PAGE_COVER, MediaPurpose.PAGE_BACKGROUND)) {
            assertThat(mediaService.upload(png(), SARRA, purpose).getPurpose()).isEqualTo(purpose);
        }
        assertThat(MediaPurpose.parse("page_cover")).contains(MediaPurpose.PAGE_COVER);
        assertThat(MediaPurpose.parse(" ")).isEmpty();
    }

    @Test
    void withoutPurposeTheUploadIsAPostPhotoAsBefore() {
        assertThat(mediaService.upload(png(), SARRA).getPurpose()).isNull();
    }

    @Test
    void anUnknownPurposeIsAValidationError() throws Exception {
        mockMvc.perform(multipart("/api/v1/media").file(png()).param("purpose", "BANNER")
                        .header(CurrentUser.ID_HEADER, "user-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.purpose").value(MediaService.UNKNOWN_PURPOSE));
        verify(mediaRepository, never()).save(any());
    }

    @Test
    void aVideoIsRefusedAsAProfilePicture() throws Exception {
        MockMultipartFile video = new MockMultipartFile("file", "me.mp4", "video/mp4", Arrays.copyOf(MediaFormatTest.MP4, 64));

        mockMvc.perform(multipart("/api/v1/media").file(video).param("purpose", "AVATAR")
                        .header(CurrentUser.ID_HEADER, "user-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.file").value(MediaService.PURPOSE_IMAGE_ONLY));
        assertThat(storage.files).isEmpty();
    }

    @Test
    void aPurposeImageIsLimitedTo5Mb() {
        byte[] sixMb = Arrays.copyOf(MediaFormatTest.JPEG, 6 * 1024 * 1024);
        MockMultipartFile big = new MockMultipartFile("file", "big.jpg", "image/jpeg", sixMb);

        assertThatThrownBy(() -> mediaService.upload(big, SARRA, MediaPurpose.PAGE_COVER))
                .isInstanceOf(MediaValidationException.class)
                .hasMessage("La photo dépasse 5 Mo.");
        // The same file is still fine as a post photo (10 MB limit).
        assertThat(mediaService.upload(big, SARRA).getPurpose()).isNull();
    }

    @Test
    void anAnonymousPurposeUploadIsRefused() throws Exception {
        mockMvc.perform(multipart("/api/v1/media").file(png()).param("purpose", "AVATAR"))
                .andExpect(status().isUnauthorized());
        verify(mediaRepository, never()).save(any());
    }

    @Test
    void aPurposeImageCannotBeAttachedToAPostOrAComment() {
        Media avatar = mediaService.upload(png(), SARRA, MediaPurpose.AVATAR);

        assertThatThrownBy(() -> mediaService.attachToPost(5L, List.of(avatar.getId()), SARRA))
                .isInstanceOf(MediaValidationException.class)
                .hasMessage(MediaService.PURPOSE_NOT_ATTACHABLE)
                .extracting("field").isEqualTo("mediaIds");
        assertThatThrownBy(() -> mediaService.attachToComment(8L, List.of(avatar.getId()), SARRA))
                .hasMessage(MediaService.PURPOSE_NOT_ATTACHABLE);
        assertThat(avatar.isAttached()).isFalse();
    }

    @Test
    void theCleanupJobNeverLooksAtPurposeImages() {
        mediaService.deleteOrphans();

        verify(mediaRepository).findAllByPostIdIsNullAndCommentIdIsNullAndPurposeIsNullAndCreatedAtBefore(any());
    }

    @Test
    void theFileOfAProfilePictureIsPublic() throws Exception {
        String key = storage.store(new ByteArrayInputStream(MediaFormatTest.PNG), ".png");
        Media avatar = new Media(MediaKind.IMAGE, "image/png", MediaFormatTest.PNG.length, key, "user-1", MediaPurpose.AVATAR);
        rows.add(avatar);
        lenient().when(mediaRepository.findById(avatar.getId())).thenReturn(Optional.of(avatar));

        mockMvc.perform(get("/api/v1/media/{id}/file", avatar.getId()))
                .andExpect(status().isOk());
    }
}
