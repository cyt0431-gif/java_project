package AccountManager;

import Account.Account;

public class AccountManager {
    
    private java.util.Map<String,Account> phone_correspond_to_account_HashMap=new java.util.HashMap<>();//key=phonenumber
    private java.util.Map<String,Account> username_correspond_to_account_HashMap=new java.util.HashMap<>();//key=name
    
    public boolean accountRegister(String account_owner_name,String phone_number,String password){
        if (phone_correspond_to_account_HashMap.containsKey(phone_number)) {// 任一邊重複就直接拒絕
            throw new IllegalArgumentException("此電話號碼已綁定");// 任一邊重複就直接拒絕，確保兩邊永遠同步
        }else if(username_correspond_to_account_HashMap.containsKey(account_owner_name)){
            throw new IllegalArgumentException("使用者名稱已存在");
        }else{
            Account temp_account=new Account(account_owner_name,phone_number,password);//創建新帳號
            this.phone_correspond_to_account_HashMap.put(phone_number,temp_account);//分別推入兩個map
            this.username_correspond_to_account_HashMap.put(account_owner_name,temp_account);
            //System.out.println("帳號建立成功!");
            return true;
        }
    }

    public void deleteAccount(Account temp){//刪除帳號
        if(temp == null){
            throw new IllegalArgumentException("查無此帳戶");
        }
        this.phone_correspond_to_account_HashMap.remove(temp.getPhone(),temp);
        this.username_correspond_to_account_HashMap.remove(temp.getName(),temp);
    }
    
    public boolean findAccountByPhone(String phone_number){//用電話找帳號
        return phone_correspond_to_account_HashMap.containsKey(phone_number);
    }
    
    public boolean findAccountByUsername(String  account_owner_name){//用name找帳號
        return username_correspond_to_account_HashMap.containsKey(account_owner_name);
    }

    public Account loginByUsername(String  account_owner_name,String password){//用name登入
        if(!findAccountByUsername(account_owner_name)){
            throw new IllegalArgumentException("查無此使用者");
        }else if(username_correspond_to_account_HashMap.get(account_owner_name).checkPassword(password)){//前面是帳號後面是密碼
            //System.out.println("成功登入，歡迎"+username_correspond_to_account_HashMap.get(account_owner_name).getName()+"回來");
            return username_correspond_to_account_HashMap.get(account_owner_name);
        }else{
            throw new IllegalArgumentException("輸錯密碼了密碼的");
        }
    }
    
    public Account loginByPhone(String  phone_number,String password){//用電話登入
        if(!findAccountByPhone(phone_number)){
            throw new IllegalArgumentException("查無此電話");
        }else if(phone_correspond_to_account_HashMap.get(phone_number).checkPassword(password)){
            //System.out.println("成功登入，歡迎"+phone_correspond_to_account_HashMap.get(phone_number).getName()+"回來");
            return phone_correspond_to_account_HashMap.get(phone_number);
        }else{
            throw new IllegalArgumentException("輸錯密碼了密碼的");
        }
    }
    public String showAccount(Account account){
        return account.getName()+" "+account.getPhone();
    }
}