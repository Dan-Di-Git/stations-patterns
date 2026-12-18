package by.bch.stations;

import java.util.EnumMap;
import java.util.Map;

/** Выдаёт короткое описание станции по её типу. */
public class StationDescriber {
    private final Map<StationType, String> descriptions = new EnumMap<>(StationType.class);

    public StationDescriber() {
        descriptions.put(StationType.PASSENGER, "пассажирская станция, посадка и высадка");
        descriptions.put(StationType.FREIGHT, "грузовая станция, погрузка и выгрузка");
        descriptions.put(StationType.SORTING, "сортировочная станция, формирование составов");
        descriptions.put(StationType.BORDER, "пограничная станция, таможенный контроль");
    }

    public String describe(Station station) {
        if (station == null) {
            throw new IllegalArgumentException("Станция не задана");
        }
        String description = descriptions.get(station.getType());
        if (description == null) {
            throw new IllegalArgumentException("Неизвестный тип: " + station.getType());
        }
        return station.getName() + ": " + description;
    }
}
