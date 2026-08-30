package com.nicolasDomingos.finances;

import com.nicolasDomingos.finances.service.FinanceTracker;
import com.nicolasDomingos.finances.ui.Menu;

public class Main {
    static void main() {
        FinanceTracker financeTracker = new FinanceTracker();
        Menu menu = new Menu(financeTracker);
        menu.iniciar();
    }
}