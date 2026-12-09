package ru.bridge360.api;

import ru.bridge360.http.Handler;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.MatchingService;
import ru.bridge360.dto.MatchingDtos;

import java.util.List;

public final class MatchingHandler {

    private final MatchingService matchingService;

    public MatchingHandler(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    public Response match(Request request) {
        long vacancyId = Long.parseLong(request.pathParam("id"));
        List<MatchingDtos.MatchingResult> results = matchingService.match(vacancyId);
        return Response.json(200, results);
    }
}
