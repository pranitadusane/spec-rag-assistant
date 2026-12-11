package com.pranita.specrag;

import com.pranita.specrag.service.SpecRagService;
import com.pranita.specrag.storage.S3DocumentStorage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpecRagServiceTest {

    @Test
    void shouldReturnGroundedAnswerWithCitation() {
        SpecRagService service = new SpecRagService(new S3DocumentStorage());
        var response = service.queryStandards("What is the battery enclosure intrusion limit?", 3);

        assertFalse(response.citations().isEmpty());
        assertEquals("EV-Battery-Tray-Validation-Spec.pdf", response.citations().get(0).document());
        assertTrue(response.answer().contains("12.0 mm"));
    }
}
