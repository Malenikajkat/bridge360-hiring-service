package ru.bridge360.http;

import java.util.Map;

record RouteMatch(Route route, Map<String, String> params) {
}
