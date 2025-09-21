/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proglang;
import java.util.Scanner;
import java.io.*;
import java.io.File;
import java.util.*;
import java.util.regex.Pattern;


/**
 *
 * @author Ramoncito
 */
public class Proglang {
    static String roiLangMalakas(String msg){
        Scanner sc = new Scanner(System.in);
        System.out.print(msg);
        return sc.nextLine();
    }
    static String var2value(String src, HashMap hm){
        String result ="";
        String ops ="()+-=% /*^";
        String current="";
        for(int i=0;i<src.length();i++){
            String index = Character.toString(src.charAt(i));
            if(ops.contains(index)){
                try{
                String res = hm.get(current.trim()).toString();
                result+=res;
                current="";   
                }
                catch(Exception e){}
                result+=current;
                result+=index;
                current="";
            }
            else{
                current+=index;
            }
        }
        return result;
    }
    static void show(String[] values, HashMap hm){
        
        for(int i=1;i<values.length;i++){
            String str = values[i].trim();
            if(Pattern.matches("\".+\"", values[i].trim())){
            System.out.print(values[i]);
            }
            else if(Pattern.matches("[0-9]+(\\.[0-9]*)?", values[i])){
            System.out.print(values[i]);
            }
            else if(str.equals("\\n")){
                System.out.print("\n");
            }
            else{
            if(hm.containsKey(values[i].trim())){
            String st = String.valueOf(hm.get(values[i].trim()));
            System.out.print(st);
            }
            }
            
        }
        
        if(Pattern.matches("showln",values[0].trim())){
        System.out.print("\n");
        }
        
    }
    public static double calculate(final String str,HashMap hm) {
        try {
            return new Object() {
                int pos = -1, ch;
 
                void nextChar() {
                    ch = (++pos < str.length()) ? str.charAt(pos) : -1;
                }
 
                boolean eat(int charToEat) {
                    while (ch == ' ') nextChar();
                    if (ch == charToEat) {
                        nextChar();
                        return true;
                    }
                    return false;
                }
 
                double parse() {
                    nextChar();
                    double x = parseExpression();
                    if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                    return x;
                }
 
                double parseExpression() {
                    double x = parseTerm();
                    for (;;) {
                        if      (eat('+')) x += parseTerm(); // addition
                        else if (eat('-')) x -= parseTerm(); // subtraction
                        else if (eat('%')) x %= parseTerm();
                        else return x;
                    }
                }
 
                double parseTerm() {
                    double x = parseFactor();
                    for (;;) {
                        if      (eat('*')) x *= parseFactor(); // multiplication
                        else if (eat('/')) x /= parseFactor(); // division
                        else return x;
                    }
                }
 
                double parseFactor() {
                    if (eat('+')) return parseFactor(); // unary plus
                    if (eat('-')) return -parseFactor(); // unary minus
 
                    double x;
                    int startPos = this.pos;
                    if (eat('(')) { // parentheses
                        x = parseExpression();
                        eat(')');
                    } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numbers
                        while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                        x = Double.parseDouble(str.substring(startPos, this.pos));
                    } else if (ch >= 'a' && ch <= 'z') { // functions
                        while (ch >= 'a' && ch <= 'z') nextChar();
                        String func = str.substring(startPos, this.pos);
                        System.out.print(func);
                        x = parseFactor();
                        if (func.equals("sqrt")) x = Math.sqrt(x);
                        else if (func.equals("sin")) x = Math.sin(Math.toRadians(x));
                        else if (func.equals("cos")) x = Math.cos(Math.toRadians(x));
                        else if (func.equals("tan")) x = Math.tan(Math.toRadians(x));
                        
                        else{
                        try{
                        //x=Double.parseDouble(hm.get(func));
                        x = Double.parseDouble(String.valueOf(hm.get(func.trim())));
                        
                        }
                        catch(Exception e){
                            System.out.println("Unknown variable: "+func);
                        }
                        }
                    } else {
                        throw new RuntimeException("Unexpected: " + (char)ch);
                    }
 
                    if (eat('^')) x = Math.pow(x, parseFactor()); // exponentiation
 
                    return x;
                }
            }.parse();
        } catch (Exception e) {
            return -1;
        }
    }
    public static void main(String[] args) throws IOException{

        String path = "D:\\fProjects\\java pl\\proglang\\src\\main\\java\\com\\mycompany\\proglang\\newid.txt";
        List<String> lines = new ArrayList<>();
        RandomAccessFile rf = new RandomAccessFile(path,"r");
        HashMap<String,String> valueMap=new HashMap<>();
        HashMap<String,String> typeMap=new HashMap<>();

        String ln = "";
        String sep = "[\\(\\)\\+;]";
        String[] tokens = {}; 
        int linecount=0;
        //String regex = "[,\\.\\s]";
        String regex = "show(ln)?\\((\".*\"|.*)?(\\s?\\+\\s?.*)\\);";
        String creg ="calc\\(.+\\);";
        String inputreg = "(int|dcm|str)\\s.+\\s?=\\s?roi\\((\".+\")?\\);";
        //String creg ="calc\\([0-9]+(\\.[0-9]*)?([\\+\\-\\*/%]{1}[0-9]+(\\.[0-9]*)?)*\\);";
        String varDeclaration = "(int|dcm|str|bln)\\s.+\\s?=\\s?.+;";
        while(ln!=null){
            ln=rf.readLine();
            if(ln!=null){
            ln.trim();
            if(ln!=""){
                lines.add(ln.trim());
            }
            }
        }
        for(int i=0;i<lines.size();i++){
            String current = lines.get(i);
            if(Pattern.matches(regex,current)){
            tokens=current.split(sep);
            show(tokens,valueMap);
            }
            else if(Pattern.matches(creg, current)){
                current = current.replace("calc(","");
                current = current.replace(");","");
                current+=" ";
                current = var2value(current,valueMap);
               double a = calculate(current,valueMap);
                System.out.println(a);
            }
            else if(Pattern.matches(inputreg,current.trim())){
            current=current.trim();
            String newSep = "[\\s=;]";
            String[] getMsg = current.split("\"");
            tokens=current.split(newSep);
            //System.out.println(tokens[0]);
           // System.out.println(tokens[1]);
            //System.out.println(getMsg[0]);
            //System.out.println(getMsg[1]);
            String result = roiLangMalakas(getMsg[1]);
            valueMap.put(tokens[1],result);
            }
            else if(Pattern.matches(varDeclaration,current.trim())){
            current=current.trim();
            String newSep = "[\\s=;]";
            tokens=current.split(newSep);
            valueMap.put(tokens[1].trim(),tokens[4].trim());
            }
            
        }
       
       
    }
}
