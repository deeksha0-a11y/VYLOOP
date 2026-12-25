package com.vyloop.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vyloop.backend.model.DeliveryOutbox;
import com.vyloop.backend.repository.DeliveryOutboxRepository;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DeliveryOutboxServiceTest {

    @Test
    void queuesEncryptedEmailPayloadThatCanBeDecrypted() throws Exception {
        DeliveryOutboxRepository repository =
                mock(DeliveryOutboxRepository.class);
        DeliveryOutboxService service = new DeliveryOutboxService(
                repository,
                new ObjectMapper(),
                "test-jwt-secret");

        String link = "https://example.test/verify?token=secret-token";
        service.queueVerificationEmail(
                "member@example.test", "Member", link);

        ArgumentCaptor<DeliveryOutbox> captor =
                ArgumentCaptor.forClass(DeliveryOutbox.class);
        verify(repository).save(captor.capture());

        DeliveryOutbox delivery = captor.getValue();
        assertEquals("EMAIL_VERIFICATION", delivery.getChannel());
        assertFalse(delivery.getEncryptedPayload().contains(link));

        DeliveryOutboxService.EmailPayload payload =
                new ObjectMapper().readValue(
                        service.decrypt(delivery.getEncryptedPayload()),
                        DeliveryOutboxService.EmailPayload.class);
        assertEquals("member@example.test", payload.email());
        assertEquals("Member", payload.name());
        assertEquals(link, payload.link());
    }
}
