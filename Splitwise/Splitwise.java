package parkinglot.codeStructure.SplitWise;

import java.util.List;

public class Splitwise {
    CreateGroup("temp_name");
    AddUser(user);
    AddUserList(userList);
    // Create Expense constructor used;
    AddExpenseParticipant(expenseParticipant);
    AddExpenseParticipants(expenseParticipants);
    SplitAmount(expenseParticipants, amount);
    SettleAmount(expenseParticipantSettled);
    AddTransactionInLedger(transaction);
}

class User {
    int id;
    String name;
    int owedAmount;
    int toSettleAmount;
}

class ExpenseParticipant {
    parkinglot.codeStructure.CabBookingSystem.User user;
    int precentageShare;
    int exactAmount;
    boolean isSettled;
    int share;
}

class Group {
    int id;
    List<parkinglot.codeStructure.CabBookingSystem.User> users;
    List<Expense> expenses;
    public void CreateGroup(int name){

    }
    public void AddUser(int groupId, parkinglot.codeStructure.CabBookingSystem.User user){

    }
    public void AddUserList(int groupId, List<parkinglot.codeStructure.CabBookingSystem.User> userList){

    }
}

class Transaction {
    int id;
    int amount;
}

class Expense extends Transaction {
    parkinglot.codeStructure.CabBookingSystem.User payer;
    List<ExpenseParticipant> expenseParticipants;

    SplitStrategy splitStrategy;

    public void AddExpenseParticipant(ExpenseParticipant expenseParticipant){

    }
    public void AddExpenseParticipants(List<ExpenseParticipant> expenseParticipants){

    }
}

class Settlement extends Transaction {
    parkinglot.codeStructure.CabBookingSystem.User payer;
    parkinglot.codeStructure.CabBookingSystem.User receiver;
}

class Ledger {
    List<Transaction> transactions;
    public void AddTransaction(Transaction transaction){

    }
}

interface SplitStrategy{
    void splitAmount(List<ExpenseParticipant> expenseParticipants, int amount);
}

class EqualSplitStrategy implements SplitStrategy{
    public void splitAmount(List<ExpenseParticipant> expenseParticipants, int amount){
        System.out.println("Split amount based on EqualSplitStrategy");
    }
}

class PercentageSplitStrategy implements SplitStrategy{
    public void splitAmount(List<ExpenseParticipant> expenseParticipants, int amount){
        System.out.println("Split amount based on PercentageSplitStrategy");
    }
}

