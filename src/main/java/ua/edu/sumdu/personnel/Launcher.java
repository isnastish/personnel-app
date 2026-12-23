package ua.edu.sumdu.personnel;

import javafx.application.Application;
import ua.edu.sumdu.personnel.ui.PersonnelApplication;

/**
 * Entry point. It does not extend {@link Application}, so the program also starts from the class path,
 * without a module descriptor.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(PersonnelApplication.class, args);
    }
}
