package com.vyloop.backend.util;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PageRequestsTest {

    @Test
    void capsPageSizeAndRejectsInvalidPageParameters() {
        var page = PageRequests.of(
                2, PageRequests.MAX_SIZE + 1, Sort.unsorted());
        assertEquals(2, page.getPageNumber());
        assertEquals(PageRequests.MAX_SIZE, page.getPageSize());

        assertThrows(
                ResponseStatusException.class,
                () -> PageRequests.of(-1, 20, Sort.unsorted()));
        assertThrows(
                ResponseStatusException.class,
                () -> PageRequests.of(0, 0, Sort.unsorted()));
    }
}
