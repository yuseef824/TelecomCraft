package dev.telecomcraft.client;
import java.util.*;
public final class PhoneContacts {
    private static String ownId="";
    private static final LinkedHashSet<String> contacts=new LinkedHashSet<>();
    private static final LinkedHashSet<String> requests=new LinkedHashSet<>();
    private static final List<String> notices=new ArrayList<>();
    private PhoneContacts(){}
    public static synchronized void setOwnId(String id){ownId=id;}
    public static synchronized String ownId(){return ownId;}
    public static synchronized void addContact(String id){contacts.add(id);}
    public static synchronized List<String> contacts(){return new ArrayList<>(contacts);}
    public static synchronized void addRequest(String id){if(!requests.contains(id))requests.add(id);}
    public static synchronized List<String> requests(){return new ArrayList<>(requests);}
    public static synchronized void resolveRequest(String id){requests.remove(id);}
    public static synchronized void notice(String s){notices.add(s);while(notices.size()>10)notices.remove(0);}
    public static synchronized List<String> notices(){return new ArrayList<>(notices);}
    public static synchronized void clearContacts(){contacts.clear();}
}
