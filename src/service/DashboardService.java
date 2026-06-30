package service;

import database.BillDAO;

public class DashboardService {
    private final BillDAO billDAO = new BillDAO();

    public double getTodayRevenue() {
        return billDAO.getTodaySales();
    }

    public int getBillCount() {
        return billDAO.getBillCount();
    }
}
