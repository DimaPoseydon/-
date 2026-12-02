package service;

import dao.EventDao;
import dao.RegistrationDao;
import model.Event;

import java.util.List;

public class EventService {
    private final EventDao eventDao = new EventDao();
    private final RegistrationDao regDao = new RegistrationDao();

    public List<Event> getAllEvents() {
        return eventDao.findAll();
    }

    public List<Event> getFilteredEvents(String keyword, String location) {
        return eventDao.findByFilter(keyword, location);
    }

    public boolean createEvent(Event event) {
        return eventDao.save(event);
    }

    public boolean deleteEvent(long id) {
        return eventDao.delete(id);
    }

    public List<Event> getMyEvents(long userId) {
        return regDao.findEventsByUser(userId);
    }

    public String registerToEvent(long userId, long eventId) {
        if (regDao.isRegistered(userId, eventId)) {
            return "Вы уже зарегистрированы на это мероприятие.";
        }
        Event event = getAllEvents().stream().filter(e -> e.id() == eventId).findFirst().orElse(null);
        if (event == null) return "Мероприятие не найдено.";

        if (regDao.countByEvent(eventId) >= event.capacity()) {
            return "К сожалению, свободных мест больше нет.";
        }

        boolean success = regDao.register(userId, eventId);
        return success ? "Успешно!" : "Ошибка при регистрации.";
    }

    public boolean cancelRegistration(long userId, long eventId) {
        return regDao.cancel(userId, eventId);
    }
}