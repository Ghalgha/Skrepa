# Результаты поиска `qwdtt` в RDTT

## Область проверки

- Репозиторий: `Ghalgha/rdtt`.
- Ветка: `main`.
- Состояние репозитория на момент проверки: commit `9e46776c29c9b063e01c856684fb11ec2814d4b7f2a6dc69d435f9ce7a7e5147`.
- Поиск: регистронезависимый, включая варианты `qwdtt`, `qWDTT`, `QWDTT`.
- Проверено: 201 текстовый файл; совпадения найдены в 34 файлах.
- Дополнительно проверен `gradlew`: совпадений нет.
- Бинарные ресурсы (изображения, шрифты, JAR и другие бинарные файлы) не проверялись. Пути файлов и каталогов совпадений не содержали.

## Найденные совпадения

### Android: идентификаторы приложения и системная интеграция

| Файл | Строки |
|---|---:|
| `app/build.gradle.kts` | 22 |
| `app/src/main/AndroidManifest.xml` | 19, 43, 52, 127, 131, 140 |
| `app/src/main/res/xml/shortcuts.xml` | 12, 23 |
| `app/src/main/java/com/wdtt/client/MainActivity.kt` | 121 |
| `app/src/main/java/com/wdtt/client/TunnelWidgetProvider.kt` | 44, 58, 71, 77, 105, 111 |
| `app/src/main/java/com/wdtt/client/NotificationHelper.kt` | 39 |
| `app/src/main/java/com/wdtt/client/QuickToggleTileService.kt` | 53, 79, 90, 96 |
| `app/src/main/res/layout/tunnel_widget.xml` | 30 |
| `app/src/main/res/values/strings.xml` | 4, 6 |

### Android: импорт, экспорт, интерфейс и служебная логика

| Файл | Строки |
|---|---:|
| `app/src/main/java/com/wdtt/client/profiles/SubscriptionImport.kt` | 34, 59, 67, 68, 168, 170 |
| `app/src/main/java/com/wdtt/client/settings/BypassShare.kt` | 12, 110 |
| `app/src/main/java/com/wdtt/client/tunnel/ConnectionDiagnostics.kt` | 165 |
| `app/src/main/java/com/wdtt/client/tunnel/RawTunVpnService.kt` | 57 |
| `app/src/main/java/com/wdtt/client/tunnel/TunnelService.kt` | 763 |
| `app/src/main/java/com/wdtt/client/ui/SupportNoticeDialog.kt` | 66, 73 |
| `app/src/main/java/com/wdtt/client/ui/admin/AdminTab.kt` | 751, 774, 785, 794, 796, 851, 852, 854 |
| `app/src/main/java/com/wdtt/client/ui/exceptions/ExceptionsTab.kt` | 690 |
| `app/src/main/java/com/wdtt/client/ui/logs/LogsTab.kt` | 412, 419 |
| `app/src/main/java/com/wdtt/client/ui/profiles/ExportProfileSheet.kt` | 56, 145 |
| `app/src/main/java/com/wdtt/client/ui/profiles/ProfilesTab.kt` | 1000, 1014, 2097, 2099 |
| `app/src/main/java/com/wdtt/client/ui/settings/SettingsTab.kt` | 643, 1163, 1579, 1843 |
| `app/src/main/java/com/wdtt/client/update/AppUpdate.kt` | 23, 203, 261, 396, 402 |
| `app/src/main/java/com/wdtt/client/vk/VkApiJoin.kt` | 106 |
| `app/src/main/assets/deploy.sh` | 499 |

### Rust, серверная часть и тесты

| Файл | Строки |
|---|---:|
| `bot_links.rs` | 42, 82, 87, 120, 127, 197, 205, 217, 222, 226, 235 |
| `bypass_share.rs` | 3, 127, 239 |
| `client_main.rs` | 380 |
| `connection_diagnostics.rs` | 220 |
| `server_bot.rs` | 120, 258, 262, 388, 391, 501, 503, 509, 517, 521, 583, 587, 597, 600, 726 |
| `server_netdiag.rs` | 12, 13, 163 |
| `subscription_import.rs` | 101, 102, 131, 139, 148, 149, 222 |
| `vk_api_join.rs` | 178 |
| `go_client/turn_endpoint_test.go` | 194 |
| `server/netdiag_test.go` | 266, 269, 275, 282, 283 |

## Назначение найденных идентификаторов

Найденные вхождения относятся к разным сущностям; это не единый набор строк для безусловной замены.

| Идентификатор / форма | Назначение |
|---|---|
| `net.qwdtt.client` | Старый Android `applicationId`. |
| `net.qwdtt.client.ACTION_TOGGLE` | Имя Android action, используемого системной интеграцией. |
| `targetPackage = net.qwdtt.client` | Ссылка на пакет приложения в Android shortcuts. |
| `qwdtt://config` | URI-схема импорта конфигурации. |
| `.qwdtt` | Расширение файла конфигурации. |
| `qwdtt-bypass` | Идентификатор формата bypass-файла. |
| `qWDTT` | Отображаемое название приложения в интерфейсе, уведомлениях и диагностических сообщениях. |
| `QWDTT-DIAG`, `QWDTT-DIAG-OK` | Маркеры диагностического протокола. |
| `qwdtt-admin` | CN субъекта TLS-сертификата. |
| `qwdtt:` в `vk_api_join` | Строка-основа для UUID. |

## Вывод

Автоматически заменять все найденные вхождения на новое имя приложения нельзя: часть строк является системными идентификаторами, URI-схемой, расширением файла, маркерами протокола, форматом данных или входом для генерации UUID. Перед изменением каждой группы необходимо отдельно определить, является ли она брендингом приложения или идентификатором, от которого зависит совместимость.

Проверка охватывала текстовые файлы указанного commit. Бинарные ресурсы не входили в область проверки, поэтому результат не следует трактовать как подтверждение отсутствия `qwdtt` во всех бинарных данных репозитория.
