package lab4;

public class Main {

    public static void main(String args[]) {
        WindowManager window = new WindowManager("Lab 4", 1600, 900, true);

        window.init();

        if (args.length != 0) {
            while (!window.windowShouldClose()) {
                window.update(args[0]);
            }
        }

        window.cleanup();
    }
}
