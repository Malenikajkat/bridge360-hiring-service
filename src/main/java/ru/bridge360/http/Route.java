package ru.bridge360.http;

record Route(String method, String[] segments, Handler handler) {
}
