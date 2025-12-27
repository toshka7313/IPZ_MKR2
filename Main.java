import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 1. Інтерфейс підписника (Observer Pattern)
interface EventListener {
    void update(String eventType, String message);
}

// 2. Клас менеджера подій (Singleton Pattern)
class EventManager {
    private static EventManager instance;
    private Map<String, List<EventListener>> listeners = new HashMap<>();

    // Приватний конструктор, щоб заборонити створення через new
    private EventManager() {
        // Ініціалізація типів подій
        listeners.put("LOGIN", new ArrayList<>());
        listeners.put("LOGOUT", new ArrayList<>());
        listeners.put("ERROR", new ArrayList<>());
    }

    // Метод доступу до єдиного екземпляра
    public static EventManager getInstance() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }

    // Підписка на події
    public void subscribe(String eventType, EventListener listener) {
        List<EventListener> users = listeners.get(eventType);
        if (users != null) {
            users.add(listener);
        }
    }

    // Відписка від подій
    public void unsubscribe(String eventType, EventListener listener) {
        List<EventListener> users = listeners.get(eventType);
        if (users != null) {
            users.remove(listener);
        }
    }

    // Сповіщення всіх підписників
    public void notify(String eventType, String message) {
        List<EventListener> users = listeners.get(eventType);
        if (users != null) {
            for (EventListener listener : users) {
                listener.update(eventType, message);
            }
        }
    }
}

// 3. Компонент: Модуль логування (Concrete Observer)
class LogModule implements EventListener {
    @Override
    public void update(String eventType, String message) {
        System.out.println("[LogModule]: Записано в лог подію '" + eventType + "': " + message);
    }
}

// 4. Компонент: Інтерфейс користувача (Concrete Observer)
class UserInterface implements EventListener {
    @Override
    public void update(String eventType, String message) {
        System.out.println("[UserInterface]: Відображення для користувача: " + message);
    }
}

// 5. Компонент: Модуль авторизації (Генерує події)
class AuthModule {
    private EventManager events;

    public AuthModule() {
        this.events = EventManager.getInstance();
    }

    public void loginUser(String username) {
        // Логіка входу...
        System.out.println("\n--- Користувач " + username + " намагається увійти ---");
        events.notify("LOGIN", "AuthModule. Користувач " + username + " авторизувався.");
    }

    public void logoutUser(String username) {
        // Логіка виходу...
        System.out.println("\n--- Користувач " + username + " виходить ---");
        events.notify("LOGOUT", "AuthModule. Користувач " + username + " вийшов із системи.");
    }

    public void triggerError(String errorMsg) {
        System.out.println("\n--- Виникла помилка ---");
        events.notify("ERROR", "AuthModule. Помилка доступу: " + errorMsg);
    }
}

// Демонстрація роботи (Main class)
public class Main {
    public static void main(String[] args) {
        // Отримуємо єдиний екземпляр менеджера
        EventManager manager = EventManager.getInstance();

        // Створюємо компоненти
        LogModule logger = new LogModule();
        UserInterface ui = new UserInterface();
        AuthModule auth = new AuthModule();

        // Підписуємо компоненти на цікаві їм події
        manager.subscribe("LOGIN", logger);
        manager.subscribe("LOGIN", ui); // UI теж хоче знати про вхід

        manager.subscribe("LOGOUT", logger);

        manager.subscribe("ERROR", logger);
        manager.subscribe("ERROR", ui); // UI покаже помилку користувачу

        // Симуляція дій
        auth.loginUser("Anton_R");
        auth.triggerError("Невірний пароль");
        auth.logoutUser("Anton_R");
    }
}