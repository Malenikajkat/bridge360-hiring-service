package ru.bridge360.api;

import ru.bridge360.domain.Role;
import ru.bridge360.http.Handler;
import ru.bridge360.http.Request;
import ru.bridge360.http.Response;
import ru.bridge360.service.AccessGuard;
import ru.bridge360.service.RelocationService;
import ru.bridge360.dto.RelocationDtos;

import java.util.List;

public final class RelocationHandler {

    private final RelocationService relocationService;

    public RelocationHandler(RelocationService relocationService) {
        this.relocationService = relocationService;
    }

    public Response list(Request request) {
        long applicationId = Long.parseLong(request.pathParam("applicationId"));
        Role role = request.context().role();
        AccessGuard.requireRecruiter(role);

        List<RelocationDtos.RelocationItemResponse> items = relocationService.getItems(applicationId).stream()
                .map(RelocationDtos.RelocationItemResponse::from)
                .toList();
        return Response.json(200, new RelocationDtos.RelocationItemListResponse(items));
    }

    public Response markCompleted(Request request) {
        long applicationId = Long.parseLong(request.pathParam("applicationId"));
        String itemName = request.pathParam("itemName");
        Role role = request.context().role();
        AccessGuard.requireRecruiter(role);

        var item = relocationService.markCompleted(applicationId, itemName);
        return Response.json(200, RelocationDtos.RelocationItemResponse.from(item));
    }
}
