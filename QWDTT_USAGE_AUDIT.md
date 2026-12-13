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


---

# Результаты поиска `wdtt` в RDTT

## Область проверки

- Репозиторий: `Ghalgha/rdtt`.
- Ветка: `main`.
- Commit: `125d19ae308672b389b3266d9c3e2604ee424b13cfa9a0412ec5e39765c852f8`.
- Поиск: регистронезависимый поиск подстроки `wdtt` по содержимому текстовых файлов.
- Проверено: 202 текстовых файла, включая сам `QWDTT_USAGE_AUDIT.md`; совпадения обнаружены в 100 файлах. Сам файл аудита содержит искомую подстроку и не является исходным файлом приложения. Следовательно, среди остальных файлов репозитория совпадения были в 99 файлах.
- Дерево репозитория не было обрезано. Бинарные ресурсы не проверялись.
- Поиск подстроки включает вхождения внутри `qwdtt`, `com.wdtt.client` и более длинных идентификаторов. Поэтому результаты ниже разделены по назначению, а не трактуются как отдельные упоминания названия приложения.

## Android namespace и package

`com.wdtt.client` используется как Kotlin namespace/package и встречается в путях исходников `app/src/main/java/com/wdtt/client/` и `app/src/test/java/com/wdtt/client/`. В Kotlin-файлах совпадения есть в package declarations (обычно строка 1), а также в imports и квалифицированных ссылках на классы. Это не то же самое, что Android `applicationId` `net.qwdtt.client`.

Отдельные Android-идентификаторы и ссылки:

| Файл | Строки |
|---|---:|
| `app/build.gradle.kts` | 18, 22 |
| `app/src/main/AndroidManifest.xml` | 16, 19, 24, 43, 52, 127, 131, 140 |
| `app/src/main/res/xml/shortcuts.xml` | 10, 11, 12, 21, 22, 23 |
| `app/src/main/res/layout/tunnel_widget.xml` | 30 |
| `app/src/main/res/values/strings.xml` | 4, 6 |
| `app/src/main/res/values/themes.xml` | 3 |
| `settings.gradle.kts` | 15 |

## Android: бренд, legacy-форматы и служебные идентификаторы

| Файл | Строки |
|---|---:|
| `app/src/main/java/com/wdtt/client/AppShortcuts.kt` | 11, 12 |
| `app/src/main/java/com/wdtt/client/MainActivity.kt` | 181, 353, 360, 413, 422, 881 |
| `app/src/main/java/com/wdtt/client/NotificationHelper.kt` | 15, 39 |
| `app/src/main/java/com/wdtt/client/QuickToggleTileService.kt` | 53, 79, 90, 96 |
| `app/src/main/java/com/wdtt/client/Theme.kt` | 34, 201, 219, 263 |
| `app/src/main/java/com/wdtt/client/TunnelWidgetProvider.kt` | 44, 58, 71, 77, 105, 111 |
| `app/src/main/java/com/wdtt/client/WdttApplication.kt` | 7 |
| `app/src/main/java/com/wdtt/client/security/SecureStringStore.kt` | 17 |
| `app/src/main/java/com/wdtt/client/profiles/SubscriptionImport.kt` | 34, 59, 67, 68, 168, 170 |
| `app/src/main/java/com/wdtt/client/settings/BypassShare.kt` | 12, 110 |
| `app/src/main/java/com/wdtt/client/tunnel/ConnectionDiagnostics.kt` | 165 |
| `app/src/main/java/com/wdtt/client/tunnel/ConnectionPipeline.kt` | 102, 103, 105, 111 |
| `app/src/main/java/com/wdtt/client/tunnel/RawTunVpnService.kt` | 57 |
| `app/src/main/java/com/wdtt/client/tunnel/TunFdBridge.kt` | 41 |
| `app/src/main/java/com/wdtt/client/tunnel/TunnelManager.kt` | 302, 307, 364, 918, 1754, 2243, 2308, 2312, 2314 |
| `app/src/main/java/com/wdtt/client/tunnel/TunnelService.kt` | 619, 639, 763 |
| `app/src/main/java/com/wdtt/client/tunnel/WireGuardHelper.kt` | 22, 32, 73 |
| `app/src/main/java/com/wdtt/client/ui/SupportNoticeDialog.kt` | 66, 73 |
| `app/src/main/java/com/wdtt/client/ui/admin/AdminTab.kt` | 74, 75, 76, 459, 462, 751, 752, 774, 785, 787, 788, 791, 794, 796, 851, 852, 854, 857, 859, 860, 862 |
| `app/src/main/java/com/wdtt/client/ui/deploy/DeployTab.kt` | 47, 432, 434, 440, 444, 470, 471, 981, 1180, 1196, 1314, 1329, 1330, 1331, 1357, 1364, 1365, 1366, 1367, 1375, 1376, 1378, 1381, 1387, 1404, 1405, 1514, 1515, 1516, 1517, 1524, 1527, 1535, 1537, 1538, 1539, 1540, 1541, 1542, 1543, 1544, 1545, 1548, 1549, 1550, 1556, 1559, 1560, 1561, 1567, 1765, 1771 |
| `app/src/main/java/com/wdtt/client/ui/diagnostics/DiagnosticsUi.kt` | 68, 77, 78, 515, 517 |
| `app/src/main/java/com/wdtt/client/ui/exceptions/ExceptionsTab.kt` | 690 |
| `app/src/main/java/com/wdtt/client/ui/logs/LogsTab.kt` | 40, 114, 134, 160, 181, 197, 219, 224, 235, 248, 255, 311, 312, 313, 314, 341, 353, 412, 419, 428 |
| `app/src/main/java/com/wdtt/client/ui/profiles/ExportProfileSheet.kt` | 56, 145, 160 |
| `app/src/main/java/com/wdtt/client/ui/profiles/ProfilesTab.kt` | 1000, 1014, 1202, 2070, 2071, 2073, 2083, 2097, 2099, 2298 |
| `app/src/main/java/com/wdtt/client/ui/settings/SettingsTab.kt` | 38, 643, 1163, 1579, 1843 |
| `app/src/main/java/com/wdtt/client/update/AppUpdate.kt` | 23, 203, 261, 396, 402 |
| `app/src/main/java/com/wdtt/client/vk/CaptchaWebViewManager.kt` | 73, 74, 86, 91, 93, 104, 109, 114, 119, 121, 237, 316 |
| `app/src/main/java/com/wdtt/client/vk/ManlCaptchaWebViewManager.kt` | 155, 156, 168, 170, 181, 186, 191, 193, 208, 328 |
| `app/src/main/java/com/wdtt/client/vk/VkApiJoin.kt` | 106 |
| `app/src/main/java/com/wdtt/client/vk/VkAuthWebViewManager.kt` | 106, 107, 116, 136, 155, 156, 157, 158, 239, 241, 245, 246, 247, 252, 253, 256, 257, 261, 264, 271, 275, 276, 277, 278, 279, 280, 508, 644, 973, 1005, 1006, 1012, 1129, 1381, 1547 |
| `app/src/main/java/com/wdtt/client/vk/VkCallHashGenerator.kt` | 155 |
| `app/src/main/assets/deploy.sh` | 3, 11, 14–28, 43, 79, 250–300, 314–370, 375–402, 415, 419, 440, 471–517, 520–610, 618–635, 640–655, 664, 670–680, 691, 694, 697, 698 |

Таблицы выше не являются полным построчным реестром всех 99 исходных файлов: в них приведены сгруппированные и выборочные примеры. В частности, Kotlin package/import prefix `com.wdtt.client` встречается в большем числе файлов, чем перечислено в таблице; диапазоны `deploy.sh` также сгруппированы. Поэтому по этому разделу нельзя определить полный перечень файлов и всех строк без повторного полного сканирования. Сам `QWDTT_USAGE_AUDIT.md` исключён из списка исходников.

## Rust, Go, сервер и тесты

| Файл | Строки |
|---|---:|
| `bot_links.rs` | 42, 82, 87, 108, 117, 120, 127, 197, 205, 217, 222, 226, 235 |
| `bypass_share.rs` | 3, 127, 239 |
| `client_main.rs` | 380, 708, 1487, 1515 |
| `connection_diagnostics.rs` | 220 |
| `deploy_helpers.rs` | 80, 133, 181, 193, 232, 238, 267, 268, 270, 277–284, 297, 300, 323, 326, 341, 342, 354, 360, 361, 368–371, 382 |
| `errhint.rs` | 5, 13 |
| `go_client/netdiag_test.go` | 49 |
| `go_client/turn_endpoint_test.go` | 194 |
| `nat.rs` | 54, 63, 85, 92, 103, 125, 134, 141, 148, 159, 186, 195, 204, 211, 219, 227, 242, 249, 257, 264, 271, 278, 285, 289 |
| `profile_api.rs` | 72 |
| `server/netdiag_test.go` | 266, 269, 275, 282, 283 |
| `server_bot.rs` | 120, 258, 262, 263, 388, 391, 501, 503, 509, 510, 517, 521, 583, 587, 590, 597, 600, 726 |
| `server_core.rs` | 1, 8 |
| `server_main.rs` | 60, 87, 996 |
| `server_netdiag.rs` | 12, 13, 163 |
| `subscription_import.rs` | 101, 102, 131, 139, 148, 149, 222 |
| `utilities.rs` | 139 |
| `vk_api_join.rs` | 178, 338 |
| `wrap.rs` | 11 |
| `wrap_key_store.rs` | 93 |

## Назначение найденных форм

| Форма | Назначение |
|---|---|
| `com.wdtt.client` | Kotlin namespace/package и ссылки на классы приложения. |
| `WDTT`, `qWDTT` | Старое брендовое обозначение в UI, логах, уведомлениях и серверных сообщениях. |
| `wdtt://` | Legacy URI-схема импорта профиля; поддерживается отдельно от `qwdtt://config`. |
| `WDTT-WRAP-ID-v1`, `WDTT-WRAP-v1`, `WDTT-PROFILE-ID-v1` | Строки-домены/версии, участвующие в криптографическом выводе идентификаторов и ключей. |
| `QWDTT-DIAG/1`, `QWDTT-DIAG-OK/1`, `QWDTT-DIAG-v1` | Маркеры и контекст диагностического протокола. |
| `wdtt-server`, `wdtt.service` | Имя серверного бинарника и systemd-службы. |
| `wdtt0`, `wdttraw0`, `wdtt`, `wdttraw`, `wdtt_mangle`, `wdttraw_mangle` | Имена сетевых интерфейсов и таблиц/цепочек firewall. |
| `/etc/wdtt`, `99-wdtt.conf` | Каталог конфигурации и sysctl-файл сервера. |
| `WDTT_*`, `WDTT_MANAGED`, `WDTT_PROGRESS`, `WDTT_DEPLOY_OK`, `WDTT_ADMIN_PIN` | Переменные окружения, метки firewall и маркеры протокола развёртывания. |
| `wdtt.settings.secrets`, `wdtt_tun_fd_*`, `wdtt_tunnel_cpu`, `wdtt:wifi_perf` | Имена Android-хранилища и системных ресурсов/блокировок. |
| `WdttCaptcha`, `WdttVkAuth`, `__wdtt_*` | Имена JavaScript bridge и внутренних JS-переменных WebView. |
| `state=wdtt` | Значение OAuth state в ссылках VK. |
| `qwdtt:` | Префикс, используемый при генерации UUID; это отдельная строка, не legacy-схема `wdtt://`. |

## Вывод

Совпадения `wdtt` нельзя заменять одной массовой операцией. Они включают Kotlin namespace, старую брендовую надпись, legacy-формат профилей, серверные имена, системные сетевые ресурсы, маркеры развёртывания, криптографические домены и JavaScript bridge. Замена любой такой группы требует отдельного решения с учётом совместимости Android, уже установленных серверов, импортируемых профилей и протоколов.

Проверка охватывает содержимое 202 текстовых файлов на указанном commit, из которых один — сам файл аудита; 201 файл составляют остальные файлы репозитория. Бинарные файлы и бинарное содержимое ресурсов не проверялись. Число 99 означает количество исходных файлов с совпадениями, но приведённые таблицы не дают исчерпывающего перечня этих файлов и строк. Совпадения в путях исходников `com/wdtt` являются отдельным проявлением namespace и также должны учитываться при возможном переименовании package.
