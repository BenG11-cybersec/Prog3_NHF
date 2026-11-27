package support;

import support.*;
import exceptions.*;

//This class the encoding and decoding for the HTTP protocol
//It basically a symmetric encoding algorithm, so it encodes and ecodes the message with the same secret key
//stored only at keys owner.
//The algorithm is a simple XOR operation, so it goes through the message and for every letter it XOR s 
//it with the privat key letter at same position adn gets a new letter from it what will be in the ciphertext, but
//The porgram only do this with the letters from the english alphabet. 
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
            //Get the messages each letters at which pos in table
            int temp = table.indexOf(m.charAt(i));
            //We only change the letters
            if(temp == -1){
                res += m.charAt(i);
                continue;
            }
            //Get the private key next letters ascii num mod table lenght
            int shift = private_key.charAt(k) % table.length();
            //Add this two together but we have to stay inside the tbale lenght
            temp = (temp + shift) % table.length();
            //The result will be added to the ciphertetx
            res += table.charAt(temp);
            //We go to the next private key letter, paying attention to the length of private key
            k = (k + 1) % private_key.length();
        }
        return res;
    }   

    public String decode(String m, String check){
        //We pat checks if the calling object has the right key as its a public method(in real world ofcourse this check is not proper) 
        if(!private_key.equals(check)) throw new UnAuthorizedNode("Wrong private key");
        String res = "";
        int k = 0;
        for(int i = 0; i < m.length(); i++){
            //Get the ciphertext next letter
            int temp = table.indexOf(m.charAt(i));
            //Not letters are not encoded
            if(temp == -1){
                res += m.charAt(i);
                continue;
            }
            //Get the next private key letter 
            int shift = private_key.charAt(k) % table.length();
            //At decoding we use subtracting as the inverse of adding in encoding
            temp = (temp - shift) % table.length();
            //Minus numbers will be replaced with its positive pair in respect of the rules for modulo operations
            if(temp < 0) temp += table.length();
            //Get the right letter
            res += table.charAt(temp);
            //And then goes forward with the private key
            k = (k + 1) % private_key.length();
        }
        return res;
    }

}
