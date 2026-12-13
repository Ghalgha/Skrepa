# Результаты поиска `qwdtt` в RDTT

## Область проверки

- Репозиторий: `Ghalgha/rdtt`.
- Ветка: `main`.
- Проверено по текущему состоянию ветки `main`, commit `03d4e241b30866b61fec718a33091e450866794fd5902cc0ff0d472e5c191168`.
- Поиск: регистронезависимый, включая варианты `qwdtt`, `qWDTT`, `QWDTT`.
- По прежнему списку проверено содержимое 60 файлов; `wdtt` или `qwdtt` найдено в 43 из них. 17 файлов без совпадений удалены из списка.
- Дополнительно проверен `gradlew`: совпадений нет.
- Бинарные ресурсы (изображения, шрифты, JAR и другие бинарные файлы) не проверялись. Пути файлов в текущем дереве проверялись отдельно; Kotlin-файлы указаны по их актуальным путям.

## Найденные совпадения

### Android: идентификаторы приложения и системная интеграция

| Файл | Совпадение в текущем файле |
|---|---:|
| `app/src/main/AndroidManifest.xml` | есть |
| `app/src/main/res/xml/shortcuts.xml` | есть |
| `app/src/main/java/dev/skrp/client/MainActivity.kt` | есть |
| `app/src/main/java/dev/skrp/client/TunnelWidgetProvider.kt` | есть |
| `app/src/main/java/dev/skrp/client/NotificationHelper.kt` | есть |

### Android: импорт, экспорт, интерфейс и служебная логика

| Файл | Совпадение в текущем файле |
|---|---:|
| `app/src/main/java/dev/skrp/client/profiles/SubscriptionImport.kt` | есть |
| `app/src/main/java/dev/skrp/client/settings/BypassShare.kt` | есть |
| `app/src/main/java/dev/skrp/client/tunnel/TunnelService.kt` | есть |
| `app/src/main/java/dev/skrp/client/ui/admin/AdminTab.kt` | есть |
| `app/src/main/java/dev/skrp/client/ui/exceptions/ExceptionsTab.kt` | есть |
| `app/src/main/java/dev/skrp/client/ui/profiles/ExportProfileSheet.kt` | есть |
| `app/src/main/java/dev/skrp/client/ui/profiles/ProfilesTab.kt` | есть |
| `app/src/main/java/dev/skrp/client/vk/VkApiJoin.kt` | есть |
| `app/src/main/assets/deploy.sh` | есть |

### Rust, серверная часть и тесты

| Файл | Совпадение в текущем файле |
|---|---:|
| `bot_links.rs` | есть |
| `bypass_share.rs` | есть |
| `client_main.rs` | есть |
| `server_bot.rs` | есть |
| `server_netdiag.rs` | есть |
| `subscription_import.rs` | есть |
| `vk_api_join.rs` | есть |
| `go_client/turn_endpoint_test.go` | есть |
| `server/netdiag_test.go` | есть |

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
- Проверено по текущему состоянию ветки `main`, commit `03d4e241b30866b61fec718a33091e450866794fd5902cc0ff0d472e5c191168`.
- Поиск: регистронезависимый поиск подстроки `wdtt` по содержимому текстовых файлов.
- По прежнему списку проверено содержимое 60 файлов; `wdtt` или `qwdtt` найдено в 43 из них. 17 файлов без совпадений удалены из списка.
- Дерево репозитория не было обрезано. Бинарные ресурсы не проверялись.
- Поиск подстроки включает вхождения внутри `qwdtt`, `com.wdtt.client` и более длинных идентификаторов. Поэтому результаты ниже разделены по назначению, а не трактуются как отдельные упоминания названия приложения.

## Android namespace и package

`com.wdtt.client` используется как Kotlin namespace/package и встречается в путях исходников `app/src/main/java/dev/skrp/client/` и `app/src/test/java/com/wdtt/client/`. В Kotlin-файлах совпадения есть в package declarations (обычно строка 1), а также в imports и квалифицированных ссылках на классы. Это не то же самое, что Android `applicationId` `net.qwdtt.client`.

Отдельные Android-идентификаторы и ссылки:

| Файл | Совпадение в текущем файле |
|---|---:|
| `app/src/main/AndroidManifest.xml` | есть |
| `app/src/main/res/xml/shortcuts.xml` | есть |
| `settings.gradle.kts` | есть |

## Android: бренд, legacy-форматы и служебные идентификаторы

| Файл | Совпадение в текущем файле |
|---|---:|
| `app/src/main/java/dev/skrp/client/MainActivity.kt` | есть |
| `app/src/main/java/dev/skrp/client/NotificationHelper.kt` | есть |
| `app/src/main/java/dev/skrp/client/TunnelWidgetProvider.kt` | есть |
| `app/src/main/java/dev/skrp/client/security/SecureStringStore.kt` | есть |
| `app/src/main/java/dev/skrp/client/profiles/SubscriptionImport.kt` | есть |
| `app/src/main/java/dev/skrp/client/settings/BypassShare.kt` | есть |
| `app/src/main/java/dev/skrp/client/tunnel/TunFdBridge.kt` | есть |
| `app/src/main/java/dev/skrp/client/tunnel/TunnelManager.kt` | есть |
| `app/src/main/java/dev/skrp/client/tunnel/TunnelService.kt` | есть |
| `app/src/main/java/dev/skrp/client/tunnel/WireGuardHelper.kt` | есть |
| `app/src/main/java/dev/skrp/client/ui/admin/AdminTab.kt` | есть |
| `app/src/main/java/dev/skrp/client/ui/deploy/DeployTab.kt` | есть |
| `app/src/main/java/dev/skrp/client/ui/exceptions/ExceptionsTab.kt` | есть |
| `app/src/main/java/dev/skrp/client/ui/profiles/ExportProfileSheet.kt` | есть |
| `app/src/main/java/dev/skrp/client/ui/profiles/ProfilesTab.kt` | есть |
| `app/src/main/java/dev/skrp/client/vk/CaptchaWebViewManager.kt` | есть |
| `app/src/main/java/dev/skrp/client/vk/ManlCaptchaWebViewManager.kt` | есть |
| `app/src/main/java/dev/skrp/client/vk/VkApiJoin.kt` | есть |
| `app/src/main/java/dev/skrp/client/vk/VkAuthWebViewManager.kt` | есть |
| `app/src/main/java/dev/skrp/client/vk/VkCallHashGenerator.kt` | есть |
| `app/src/main/assets/deploy.sh` | есть |

Список выше очищен по фактическому содержимому каждого перечисленного файла в текущем `main`. Старые номера строк не приводятся как актуальные: после предыдущих переименований они могли измениться.

## Rust, Go, сервер и тесты

| Файл | Совпадение в текущем файле |
|---|---:|
| `bot_links.rs` | есть |
| `bypass_share.rs` | есть |
| `client_main.rs` | есть |
| `deploy_helpers.rs` | есть |
| `errhint.rs` | есть |
| `go_client/netdiag_test.go` | есть |
| `go_client/turn_endpoint_test.go` | есть |
| `nat.rs` | есть |
| `profile_api.rs` | есть |
| `server/netdiag_test.go` | есть |
| `server_bot.rs` | есть |
| `server_core.rs` | есть |
| `server_main.rs` | есть |
| `server_netdiag.rs` | есть |
| `subscription_import.rs` | есть |
| `utilities.rs` | есть |
| `vk_api_join.rs` | есть |
| `wrap.rs` | есть |
| `wrap_key_store.rs` | есть |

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

Проверка ограничена файлами, уже присутствовавшими в этом аудите: все 60 файлов из списка проверены по текущему содержимому, 17 строк удалены из перечня, поскольку в соответствующих файлах больше нет `wdtt` или `qwdtt`. Это не является полным поиском по всем файлам репозитория. Бинарные ресурсы не проверялись.
