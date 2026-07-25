package com.digitalheroes.pagepulse.dto.response;

public record LinkDetail(
        String href,
        String text,
        boolean isInternal,
        boolean isBroken
) {
}
