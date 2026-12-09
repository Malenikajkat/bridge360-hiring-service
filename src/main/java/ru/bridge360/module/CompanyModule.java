package ru.bridge360.module;

import ru.bridge360.api.CompanyHandler;
import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;

public final class CompanyModule implements Module {

    @Override
    public void register(Router router, AppContext context) {
        CompanyHandler handler = new CompanyHandler(context.dataSource(), context.transactionTemplate());

        router.add("POST", "/api/companies", handler);
        router.add("GET", "/api/companies", handler);
    }
}
