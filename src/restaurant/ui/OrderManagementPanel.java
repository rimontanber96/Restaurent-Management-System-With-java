package restaurant.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Order Management: tab 1 = Create Order, tab 2 = Billing (billing is part of order management). */
public class OrderManagementPanel extends JPanel implements Refreshable {

    private OrderPanel orderPanel = new OrderPanel();
    private BillingPanel billingPanel = new BillingPanel();
    private JTabbedPane tabs = Theme.tabs();

    public OrderManagementPanel() {
        setLayout(new BorderLayout(0, 8));
        setBackground(Theme.WHITE);
        setBorder(new EmptyBorder(20, 25, 10, 25));
        add(Theme.title("Order Management"), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        tabs.addTab("1. Create Order", orderPanel);
        tabs.addTab("2. Billing", billingPanel);
        tabs.addChangeListener(e -> refresh());   // reload the tab that was opened

        // after an order is saved, open Billing with that order selected
        orderPanel.setOrderPlacedListener(orderId -> {
            tabs.setSelectedComponent(billingPanel);
            billingPanel.selectOrder(orderId);
        });
    }

    @Override
    public void refresh() {
        Component tab = tabs.getSelectedComponent();
        if (tab instanceof Refreshable) {
            ((Refreshable) tab).refresh();
        }
    }
}
