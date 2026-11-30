// LucasMatheusdePaulaMello_Patterns.java
// Padrões de Projeto: Factory Method (Criacional), Decorator (Estrutural), Strategy (Comportamental)

// ==================== FACTORY METHOD ====================
interface Notification {
    void send(String message);
}

class EmailNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("EmailFactory enviando: \"" + message + "\"");
    }
}

class SMSNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("SMSFactory enviando: \"" + message + "\"");
    }
}

class PushNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("PushFactory enviando: \"" + message + "\"");
    }
}

abstract class NotificationFactory {
    public abstract Notification createNotification();
}

class EmailNotificationFactory extends NotificationFactory {
    @Override
    public Notification createNotification() {
        return new EmailNotification();
    }
}

class SMSNotificationFactory extends NotificationFactory {
    @Override
    public Notification createNotification() {
        return new SMSNotification();
    }
}

class PushNotificationFactory extends NotificationFactory {
    @Override
    public Notification createNotification() {
        return new PushNotification();
    }
}

class NotificationService {
    private NotificationFactory factory;

    public NotificationService(NotificationFactory factory) {
        this.factory = factory;
    }

    public void sendNotification(String message) {
        Notification notification = factory.createNotification();
        notification.send(message);
    }
}

// ==================== DECORATOR ====================
interface Notifier {
    void send(String message);
}

class EmailNotifier implements Notifier {
    @Override
    public void send(String message) {
        System.out.println("Enviando EMAIL: " + message);
    }
}

abstract class NotifierDecorator implements Notifier {
    protected final Notifier wrappee;

    public NotifierDecorator(Notifier wrappee) {
        this.wrappee = wrappee;
    }

    @Override
    public void send(String message) {
        wrappee.send(message);
    }
}

class SmsDecorator extends NotifierDecorator {
    public SmsDecorator(Notifier wrappee) {
        super(wrappee);
    }

    @Override
    public void send(String message) {
        super.send(message);
        System.out.println("Enviando SMS: " + message);
    }
}

class SlackDecorator extends NotifierDecorator {
    public SlackDecorator(Notifier wrappee) {
        super(wrappee);
    }

    @Override
    public void send(String message) {
        super.send(message);
        System.out.println("Enviando SLACK: " + message);
    }
}

// ==================== STRATEGY ====================
interface DiscountStrategy {
    double apply(double subtotal);
}

class NoDiscount implements DiscountStrategy {
    @Override
    public double apply(double subtotal) {
        return subtotal;
    }
}

class PercentageDiscount implements DiscountStrategy {
    private final double percent;

    public PercentageDiscount(double percent) {
        this.percent = percent;
    }

    @Override
    public double apply(double subtotal) {
        return subtotal * (1 - percent / 100);
    }
}

class FixedDiscount implements DiscountStrategy {
    private final double amount;

    public FixedDiscount(double amount) {
        this.amount = amount;
    }

    @Override
    public double apply(double subtotal) {
        double total = subtotal - amount;
        return Math.max(total, 0);
    }
}

class Cart {
    private final double subtotal;
    private DiscountStrategy strategy;

    public Cart(double subtotal, DiscountStrategy strategy) {
        this.subtotal = subtotal;
        this.strategy = strategy;
    }

    public void setDiscountStrategy(DiscountStrategy strategy) {
        this.strategy = strategy;
    }

    public double total() {
        return strategy.apply(subtotal);
    }
}

// ==================== MAIN ====================
public class LucasMatheusdePaulaMello_Patterns {
    public static void main(String[] args) {
        System.out.println("=== FACTORY METHOD ===");
        NotificationService emailService = new NotificationService(new EmailNotificationFactory());
        NotificationService smsService = new NotificationService(new SMSNotificationFactory());
        NotificationService pushService = new NotificationService(new PushNotificationFactory());

        String msg = "Bem-vindo ao sistema!";
        emailService.sendNotification(msg);
        smsService.sendNotification(msg);
        pushService.sendNotification(msg);

        System.out.println("\n=== DECORATOR ===");
        // Apenas email
        Notifier n1 = new EmailNotifier();
        n1.send("Olá");
        System.out.println();

        // Email + Slack
        Notifier n2 = new SlackDecorator(new EmailNotifier());
        n2.send("Promoção");
        System.out.println();

        // Email + SMS + Slack
        Notifier n3 = new SlackDecorator(new SmsDecorator(new EmailNotifier()));
        n3.send("Sistema fora");

        System.out.println("\n=== STRATEGY ===");
        Cart cart = new Cart(200, new NoDiscount());
        System.out.println("Total (sem desconto): " + cart.total());

        cart.setDiscountStrategy(new PercentageDiscount(10));
        System.out.println("Total (10%): " + cart.total());

        cart.setDiscountStrategy(new FixedDiscount(20));
        System.out.println("Total (-20): " + cart.total());
    }
}