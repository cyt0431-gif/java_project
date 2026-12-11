package AccountManager;

public class test {
    public static void main(String[] args){
        AccountManager AccountList=new AccountManager();
        for(int i=0;i<10;i++){
            AccountList.accountRegister("你媽"+i,"090576157"+i,"Password"+i);
        }
        System.out.println(AccountList.findAccountByUsername("你媽6"));
        System.out.println(AccountList.findAccountByPhone("0905761576"));
        for(int i=0;i<10;i++){
            AccountList.loginByUsername("你媽"+i, "Password"+i);
            if(i==2){
                AccountList.loginByUsername("你媽", "Password"+i);
            }
        }
    }
}