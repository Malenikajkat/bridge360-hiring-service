package ru.bridge360.module;

import ru.bridge360.http.AppContext;
import ru.bridge360.http.Router;

public interface Module {
    void register(Router router, AppContext context);
}
