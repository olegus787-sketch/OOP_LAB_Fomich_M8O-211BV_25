# Лабораторная работа № 2
Вариант 22. Фабричный метод. Реклама. Java.

## Сборка и запуск (JDK 17)
```sh
cd LAB_2
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
java -cp out Main --test
```

## Структура
| Класс | Собственные поля | Методы без геттеров и сеттеров |
|---|---|---|
| Advertisement | title, text, budget | calculateCost, publish, isAffordable |
| OnlineAdvertisement | platform, impressions, costPerThousand | calculateCost, publish, estimateClicks |
| PrintAdvertisement | publication, copies, pricePerCopy | calculateCost, publish, increaseCopies |
| AdvertisementFactory | title, text, budget | createAdvertisement, estimateCost, canPublish, runCampaign |
| OnlineAdvertisementFactory | platform, impressions, costPerThousand | createAdvertisement, expandReach, estimateReachCost |
| PrintAdvertisementFactory | publication, copies, pricePerCopy | createAdvertisement, expandCirculation, estimateCirculationCost |
| Main | onlineFactory, printFactory, heading | showCampaign, run, totalCost, main |

Все поля закрыты, для них предусмотрены геттеры и сеттеры. Фабричный метод createAdvertisement объявлен в абстрактном создателе и переопределен конкретными фабриками. Общий алгоритм runCampaign не зависит от конкретного продукта.

## SOLID
- SRP: продукты моделируют рекламу, фабрики создают продукты и управляют запуском, Main демонстрирует работу.
- OCP: новый канал добавляется новой парой продукт/фабрика без изменения базового алгоритма.
- LSP: обе реализации используются через базовые типы.
- ISP: общий контракт содержит только операции, применимые к обоим видам рекламы.
- DIP: алгоритм запуска и демонстрация работают с абстрактными типами.

## Тестирование
Режим --test проверяет типы создаваемых объектов, стоимость 500 и 600, сумму 1100, отказ при превышении бюджета и отклонение отрицательного бюджета. Публикация моделируется текстовым сообщением, без реального размещения рекламы.
