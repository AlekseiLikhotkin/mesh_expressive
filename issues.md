# Баги и недоработки МЭШ Expressive (статус после багфикса `2.4.8.8`)

Источники:
- Основной чат `Чат МЭШ expressive` (`-1004379014136`, последние 500 сообщений: `#132`–`#638`).
- Чат тестеров `мэш тестеры` (`@emesh_testers`, последние 87 сообщений: `#1`–`#87`).
- Сверка и исправления выполнены по декомпилированным бандлам (`dnevnik_3.90.16_decompiled.js`, `test_player.js`, `gosuslugi_school`, `fgis`).

---

## Исправлено в коде `2.4.8.8` (проверено юнит-тестами, требует проверки в релизном APK)

1. **Запуск ЦДЗ и `unauthorized` / редирект в плеере (`test_player.js`)**
   - **Что сделано:** В `TestExecutionWebViewDialog.kt` убран конфликт `auth_token === aupd_token` (который по логике `test_player.js` уводил плеер на `/catalogue?waitingForLogin`), выставляются строго 3 cookie официального `LessonMaterial` (`aupd_token`, `aupd_current_role=2:1` или `2:32` для СПО, `student_person_id`), убран кастомный суффикс User-Agent `MeshClient/2.0 MobileApp` и лишние заголовки в `loadUrl`. В `MeshRepository.kt` исправлен `launcherPath` для `MOSCOW_COLLEGE`.

2. **Пустая вкладка «с ЦДЗ» на экране домашних заданий**
   - **Что сделано:** В `MeshRepository.kt` добавлен парсинг `materials_amount` (`selected_mode == "execute"` -> `hasDigitalTest = true`) и `countExecute` из `EventCalendar`, слияние дублей ДЗ с сохранением `hasDigitalTest` и `lessonId`, а также догрузка материалов/тестов ДЗ через `POST /api/family/materials/v1/additional_materials` даже при `lesson_id == null` (`MeshMainViewModel.openHomeworkDetails`).

3. **Региональные порталы (ФГИС «Моя школа» / ЕПГУ / МО)**
   - **Что сделано:** В `MeshRepository.kt` добавлен polling HTTP `202` (до 60 сек с шагом 3 сек, как в `gosuslugi_school`) для `POST api/myschool/v1/datamart`, остановка при неактивном регионе (`!regionActive && !collegeRegionActive`) и при ошибках/таймауте `welcome` без провала в `datamart`, запрос `student_statsubject`, `interval_id = null` для `school_teaching_staff`/ДСП, а также отключение вызовов московского `school.mos.ru/api/ej/rating/v1` для МО (`supportsMoscowExclusiveFeatures`). В `GosuslugiMapper.kt` учтены `data_status == "error"`, `statSubjects` и фильтрация по `student_id`.

4. **Рассинхрон последней оценки с официальным МЭШ**
   - **Что сделано:** В `MeshRepository.kt` и `MarksScreen.kt` оценки конкретного периода дополняются свежими оценками из `GET /marks` (а не ограничиваются кэшированным `subject_marks/short`), добавлена передача `Cache-Control: no-cache` при ручном обновлении (`refreshData`) и очередь `pendingForceRefresh` при параллельном стартовом обновлении.

5. **Фото и сканы работ, прикреплённые к оценке**
   - **Что сделано:** В `MeshApiService.kt` и `MeshRepository.kt` (`getMarkDetails`) исправлен query-параметр `student_id` на `person_id` (`contingentGuid`) по спецификации МЭШ 3.90.16, убран фейковый fallback демо-оценки `"5"` при ошибке, а в `LessonDetailBottomSheet.kt` добавлено формирование имени для `result_files` и скачивание не-картинок через `MeshFileDownloader`.

6. **Некорректные границы триместров и четвертей**
   - **Что сделано:** В `MeshExtendedApi.kt`, `MeshRepository.kt`, `DateUtils.kt` и `MarksScreen.kt` добавлен запрос реальных периодов школы `GET {ejPrefix}/core/family/v1/periods_schedules?student_profile_id={studentId}` (`!is_vacation`), выбор текущего периода на каникулах по `getClosestLearningPeriod` (`min |end_date - today|`), а также парсинг числовых коротких дат (`1.09`, `28.1`).

7. **Задания за «звёзды» (геймификация)**
   - **Что сделано:** В `MeshApiService.kt` и `MeshRepository.kt` убрано лишнее поле `profileId` из тела `WorksSearchRequest`, добавлена передача `parallelIds` и `workTypeIds = [0]`, параллельная загрузка выполненных (`WON`), добавлены эндпоинты деталей/участия в турнирах (`GET/POST profiles/{profileId}/works/{workId}`), синхронизация профиля и списка после `claimWorkPoints`, а в `GiftsScreen.kt` добавлены бейджи «Задание дня» / «Задание недели».

8. **Мелкие UI/UX-недоработки**
   - **Что сделано:** В `LessonScheduleItem` (`MeshModels.kt`), `MeshRepository.kt`, `SettingsScreen.kt`, `ScheduleScreen.kt` и `DashboardScreen.kt` добавлено определение доп. образования (`source == "AE" / "EC"`) и переключатель «Скрывать кружки и внеурочку» в настройках расписания; уточнён комментарий форматирования времени без секунд в `DateUtils.kt`.

9. **Релизная подпись APK**
   - **Что сделано:** Сгенерирован постоянный `release.keystore` (`keystore.properties`, оба добавлены в `.gitignore`), настроена release-конфигурация подписи в `app/build.gradle.kts` (при наличии `keystore.properties`). При первом переходе с `debug.keystore` потребуется переустановка поверх старой версии.
