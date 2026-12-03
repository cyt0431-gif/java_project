public class Account {
    private String accountownername;
    private String phone_number;
    private String password;
    public Account(String accountownername,String phone_number,String password){
        if(accountownername == null || accountownername.isBlank()){
            throw new IllegalArgumentException("帳戶名稱不可為空");
        }else{
            this.accountownername=accountownername;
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
            throw new IllegalArgumentException("密碼不得小於六個位元"); //(報告詹民洪長官，陳佑倉覺得你這便蠻有創意的)
        }else{
            this.password=password;
        }
    }
}
