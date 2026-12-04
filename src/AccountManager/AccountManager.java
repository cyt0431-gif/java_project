import Account.Account;
public class AccountManager {
    private java.util.Map<String,String> phone_correspond_to_passwordHashMap=new java.util.HashMap<>();
    private java.util.Map<String,String> username_correspond_to_passwordHashMap=new java.util.HashMap<>();
    public boolean accountRegister(String account_owner_name,String phone_number,String password){
        Account temp_account=new Account(account_owner_name,phone_number,password);
        this.phone_correspond_to_passwordHashMap.put(phone_number,password);
        this.username_correspond_to_passwordHashMap.put(account_owner_name,password);
        return true;
    }
    public void deleteAccount(String account_owner_name,String phone_number,String password){
        this.phone_correspond_to_passwordHashMap.remove(phone_number,password);
        this.username_correspond_to_passwordHashMap.remove(account_owner_name,password);
    }
    public boolean findAccountByPhone(String phone_number){
        if(phone_correspond_to_passwordHashMap.containsKey(phone_number)){
            return true;//帳號存在
        }else{
            return false;
        }
    }
    public boolean findAccountByUsername(String  account_owner_name){
        if(phone_correspond_to_passwordHashMap.containsKey( account_owner_name)){
            return true;
        }else{
            return false;
        }
    }
    public boolean loginByUsername(String  account_owner_name,String password){
        if(phone_correspond_to_passwordHashMap.get( account_owner_name)==password){
            return true;
        }else{
            return false;
        }
    }
    public boolean loginByPhone(String  phone_number,String password){
        if(phone_correspond_to_passwordHashMap.get(phone_number)==password){
            return true;
        }else{
            return false;
        }
    }
}
