package support;

import support.*;
import exceptions.*;

public class Cipher {
    private final String table = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private String private_key;
    public Cipher(String pk){
        private_key = pk;
    }
    public String encode(String m){
        String res = "";
        int k = 0;
        for(int i = 0; i < m.length(); i++){
            int temp = table.indexOf(m.charAt(i));
            //We only change the letters
            if(temp == -1){
                res += m.charAt(i);
                continue;
            }
            int shift = private_key.charAt(k) % table.length();
            temp = (temp + shift) % table.length();
            res += table.charAt(temp);
            k = (k + 1) % private_key.length();
        }
        return res;
    }   
    public String decode(String m, String check){
        if(!private_key.equals(check)) throw new UnAuthorizedNode("Wrong private key");
        String res = "";
        int k = 0;
        for(int i = 0; i < m.length(); i++){
            int temp = table.indexOf(m.charAt(i));
            if(temp == -1){
                res += m.charAt(i);
                continue;
            }
            int shift = private_key.charAt(k) % table.length();
            temp = (temp - shift) % table.length();
            if(temp < 0) temp += table.length();
            res += table.charAt(temp);
            k = (k + 1) % private_key.length();
        }
        return res;
    }

}
