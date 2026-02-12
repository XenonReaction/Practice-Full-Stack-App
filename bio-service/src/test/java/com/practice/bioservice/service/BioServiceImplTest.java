package com.practice.bioservice.service;

import com.practice.bioservice.model.Bio;
import com.practice.bioservice.repository.BioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class BioServiceImplTest {

    @Mock
    private BioRepository bioRepository;

    @InjectMocks
    private BioServiceImpl bioService;

    private Bio existingBio;

    @BeforeEach
    void setUp() {
        existingBio = new Bio();
        existingBio.setId("bio123");
        existingBio.setUserId("user123");
        existingBio.setContent("Original bio content");
        existingBio.setCreatedAt(Instant.now().minusSeconds(3600));
        existingBio.setUpdatedAt(Instant.now().minusSeconds(3600));
    }

    @Test
    void createOrUpdateBio_WhenBioDoesNotExist_ShouldCreateNewBio() {
        // Arrange
        when(bioRepository.findByUserId("user123")).thenReturn(Optional.empty());
        when(bioRepository.save(any(Bio.class))).thenAnswer(invocation -> {
            Bio savedBio = invocation.getArgument(0);
            savedBio.setId("newBio123");
            return savedBio;
        });

        // Act
        Bio result = bioService.createOrUpdateBio("user123", "New bio content");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo("user123");
        assertThat(result.getContent()).isEqualTo("New bio content");
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getUpdatedAt()).isNotNull();

        ArgumentCaptor<Bio> bioCaptor = ArgumentCaptor.forClass(Bio.class);
        verify(bioRepository).save(bioCaptor.capture());
        Bio capturedBio = bioCaptor.getValue();
        assertThat(capturedBio.getUserId()).isEqualTo("user123");
        assertThat(capturedBio.getContent()).isEqualTo("New bio content");
    }

    @Test
    void createOrUpdateBio_WhenBioExists_ShouldUpdateExistingBio() {
        // Arrange
        when(bioRepository.findByUserId("user123")).thenReturn(Optional.of(existingBio));
        when(bioRepository.save(any(Bio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Instant beforeUpdate = Instant.now();

        // Act
        Bio result = bioService.createOrUpdateBio("user123", "Updated bio content");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("bio123");
        assertThat(result.getUserId()).isEqualTo("user123");
        assertThat(result.getContent()).isEqualTo("Updated bio content");
        assertThat(result.getCreatedAt()).isEqualTo(existingBio.getCreatedAt());
        assertThat(result.getUpdatedAt()).isAfterOrEqualTo(beforeUpdate);

        verify(bioRepository).findByUserId("user123");
        verify(bioRepository).save(existingBio);
    }

    @Test
    void createOrUpdateBio_WhenUpdating_ShouldPreserveCreatedAt() {
        // Arrange
        Instant originalCreatedAt = existingBio.getCreatedAt();
        when(bioRepository.findByUserId("user123")).thenReturn(Optional.of(existingBio));
        when(bioRepository.save(any(Bio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Bio result = bioService.createOrUpdateBio("user123", "Updated content");

        // Assert
        assertThat(result.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(result.getUpdatedAt()).isAfter(originalCreatedAt);
    }

    @Test
    void getBioByUserId_WhenBioExists_ShouldReturnBio() {
        // Arrange
        when(bioRepository.findByUserId("user123")).thenReturn(Optional.of(existingBio));

        // Act
        Optional<Bio> result = bioService.getBioByUserId("user123");

        // Assert
        assertThat(result).isPresent()
                .hasValueSatisfying(bio -> {
                    assertThat(bio.getId()).isEqualTo("bio123");
                    assertThat(bio.getUserId()).isEqualTo("user123");
                    assertThat(bio.getContent()).isEqualTo("Original bio content");
                });

        verify(bioRepository).findByUserId("user123");
    }

    @Test
    void getBioByUserId_WhenBioDoesNotExist_ShouldReturnEmpty() {
        // Arrange
        when(bioRepository.findByUserId("user999")).thenReturn(Optional.empty());

        // Act
        Optional<Bio> result = bioService.getBioByUserId("user999");

        // Assert
        assertThat(result).isEmpty();

        verify(bioRepository).findByUserId("user999");
    }

    @Test
    void createOrUpdateBio_ShouldAlwaysSetUpdatedAt() {
        // Arrange
        when(bioRepository.findByUserId("user123")).thenReturn(Optional.empty());
        when(bioRepository.save(any(Bio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Bio result = bioService.createOrUpdateBio("user123", "Content");

        // Assert
        assertThat(result.getUpdatedAt()).isNotNull();
        verify(bioRepository).save(any(Bio.class));
    }
}
