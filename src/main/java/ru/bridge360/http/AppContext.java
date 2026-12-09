package ru.bridge360.http;

import ru.bridge360.config.AppConfig;
import ru.bridge360.db.TransactionTemplate;

import javax.sql.DataSource;

public record AppContext(DataSource dataSource, TransactionTemplate transactionTemplate, AppConfig config) {
}
