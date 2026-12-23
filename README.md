<p align="center"><img src="docs/icon.svg" width="120" alt="YoloMail"></p>

<h1 align="center">YoloMail</h1>

<p align="center">Почта, которая вырезает трекеры из писем<br>и умеет отменять отправку</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-7%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android: 7+">
  <a href="https://github.com/thunderbird/thunderbird-android"><img src="https://img.shields.io/badge/%D0%BE%D1%81%D0%BD%D0%BE%D0%B2%D0%B0-Thunderbird_26.1-6750A4?style=for-the-badge" alt="основа: Thunderbird 26.1"></a>
  <img src="https://img.shields.io/badge/%D0%BB%D0%B8%D1%86%D0%B5%D0%BD%D0%B7%D0%B8%D1%8F-Apache_2.0-4F378B?style=for-the-badge" alt="лицензия: Apache 2.0">
</p>

<p align="center"><a href="https://yolo.pyfold.org"><b>Скачать APK</b></a></p>

> [!NOTE]
> Пока это тестовая сборка. Вход через «Войти с Google / Microsoft / Yahoo» не работает: ключи Thunderbird форку использовать нельзя. Нужен пароль приложения или свои ключи в `TbOAuthConfigurationFactory`.

## Возможности

- **Вид:** письма карточками, плавающая нижняя панель, 12 цветов темы и цвета обоев, чёрный фон, скругление и размер текста
- **Приватность:** блокировка по отпечатку, вырезание трекеров открытия, очистка ссылок и предупреждение о подменных, скрытие текста в уведомлениях, запрет снимков экрана. Часовой пояс и название приложения в письмах скрыты сразу
- **Удобство:** отмена отправки, копирование кода входа из уведомления, фильтры «Люди», «Рассылки», «С файлами»

## Где что лежит

| Путь | Что внутри |
|---|---|
| `core/yolo` | логика форка |
| `feature/yolo` | экран настроек |
| `legacy/ui/legacy/.../ui/yolo` | список и письмо |
| `tools/gen_themes.py` | создаёт цвета тем |

## Сборка

APK собирает GitHub Actions. На своём сервере: `YOLO_BUILD_HOST=root@сервер tools/build.sh`, готовый файл появится в `dist/`.

## Лицензия

[Apache 2.0](LICENSE), как у оригинала. Неофициальный форк, не связан с Mozilla и проектом Thunderbird. Документация оригинала: [thunderbird-android](https://github.com/thunderbird/thunderbird-android#readme).
