package Account;

public class Account {
    private String account_owner_name;
    private String phone_number;
    private String password;
    public Account(String account_owner_name,String phone_number,String password){
        if(account_owner_name == null || account_owner_name.isBlank()){
            throw new IllegalArgumentException("帳戶名稱不可為空");
        }else{
            this.account_owner_name=account_owner_name;
        }
        if(phone_number == null){
            throw new IllegalArgumentException("電話欄位不可為空");
        }else if(!phone_number.startsWith("09")||phone_number.length()!=10){
            throw new IllegalArgumentException("請再檢查一次輸入電話是否正確");
        }else{
            this.phone_number=phone_number;
        }
        if(password == null){
            throw new IllegalArgumentException("帳戶密碼不可為空");
        }else if(password.length()<6){
            throw new IllegalArgumentException("密碼不得小於六個位元");
        }else{
            this.password=password;
        }
    }
    public String getName(){
        return this.account_owner_name;
    }
    public String getPhone(){
        return this.phone_number;
    }
    public boolean checkPassword(String password){
        return this.password.equals(password);
    }
}