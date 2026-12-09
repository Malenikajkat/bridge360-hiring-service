package ru.bridge360.module;

import ru.bridge360.api.RelocationHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;
import ru.bridge360.repository.ApplicationRepository;
import ru.bridge360.repository.RelocationRepository;
import ru.bridge360.service.RelocationService;

public final class RelocationModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        RelocationRepository relocationRepository = new RelocationRepository(context.dataSource());
        ApplicationRepository applicationRepository = new ApplicationRepository(context.dataSource());
        RelocationService service = new RelocationService(relocationRepository, applicationRepository, context.transactionTemplate());
        RelocationHandler handler = new RelocationHandler(service);

        router.add("GET", "/api/applications/{applicationId}/relocation", handler::list);
        router.add("POST", "/api/applications/{applicationId}/relocation/{itemName}/complete", handler::markCompleted);
    }
}
