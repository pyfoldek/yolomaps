<p align="center"><img src="docs/icon.svg" width="120" alt="YoloMaps"></p>

<h1 align="center">YoloMaps</h1>

<p align="center">Карты, которые работают без сети<br>и ничего в неё не отправляют</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-5%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android: 5+">
  <a href="https://github.com/organicmaps/organicmaps"><img src="https://img.shields.io/badge/%D0%BE%D1%81%D0%BD%D0%BE%D0%B2%D0%B0-Organic_Maps-6750A4?style=for-the-badge" alt="основа: Organic Maps"></a>
  <img src="https://img.shields.io/badge/%D0%BB%D0%B8%D1%86%D0%B5%D0%BD%D0%B7%D0%B8%D1%8F-Apache_2.0-4F378B?style=for-the-badge" alt="лицензия: Apache 2.0">
</p>

<p align="center"><a href="https://github.com/pyfoldek/yolomaps/releases/latest"><b>Скачать APK</b></a> · <a href="https://yolo.pyfold.org">Все приложения Yolo</a></p>

<p align="center">
  <img src="docs/screens/map.webp" width="24%" alt="Карта">
  <img src="docs/screens/menu.webp" width="24%" alt="Меню">
  <img src="docs/screens/search.webp" width="24%" alt="Поиск">
  <img src="docs/screens/look.webp" width="24%" alt="Оформление">
</p>

Неофициальный форк. Organic Maps Project его не делает и не поддерживает: <https://organicmaps.app>.

## Что изменено

**Вид**
- Material Design 3: крупные закруглённые карточки, плавающая панель внизу карты, меню плитками.
- 11 палитр, свой цвет, цвета обоев (Android 12+), чёрный фон для AMOLED. Палитры меняются на Android 11 и новее.
- Настраиваются скругления, размер интерфейса, размер, непрозрачность и сторона кнопок карты.

**Приватность**
- Полный офлайн: приложение не отправляет в сеть ни одного запроса.
- Tor через Orbot или свой SOCKS5. Если адрес прокси неверный, сеть блокируется, а не идёт напрямую.
- Вход по коду экрана или отпечатку, запрет скриншотов.
- Стирание истории поиска при выходе и всех следов одной кнопкой.
- Без библиотек Google, системная резервная копия отключена.

**Функции**
- Парковка: запоминает место в одно нажатие и строит пеший маршрут обратно к машине.
- Проекция навигации на лобовое стекло.
- Скорость и высота на карте без маршрута.

Карты скачиваются с серверов Organic Maps. Данные карт: © участники OpenStreetMap, ODbL.

## Сборка

APK для arm64 собирает GitHub Actions: `.github/workflows/yolomaps.yml`. Локально:

```bash
cd android && ./gradlew -Parm64 :app:assembleYoloDebug
```

Цвета по умолчанию создаёт `tools/yolo/theme.py`. Код форка лежит в `android/app/src/main/java/app/organicmaps/yolo`.

## Лицензия

Apache License 2.0, как у исходного проекта: [LICENSE](LICENSE), [NOTICE](NOTICE). Исходное описание проекта: [organicmaps/organicmaps](https://github.com/organicmaps/organicmaps#readme).
