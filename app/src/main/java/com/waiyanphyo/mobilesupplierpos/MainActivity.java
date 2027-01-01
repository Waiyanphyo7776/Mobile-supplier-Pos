package com.waiyanphyo.mobilesupplierpos;

import android.app.*;
import android.os.*;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.Typeface;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    DB db;
    LinearLayout root;
    long chosen = -1;
    String chosenName = "";

    public void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DB(this);
        getWindow().setStatusBarColor(0xff123b63);
        getWindow().setNavigationBarColor(0xff123b63);
        showHome();
    }

    void screen(String title) {
        ScrollView sc = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 14, 18, 22);
        root.setBackgroundColor(0xfff4f6f9);
        sc.addView(root);
        setContentView(sc);
        TextView h = label(title, 23, true);
        h.setTextColor(0xffffffff);
        h.setPadding(16, 18, 16, 18);
        h.setBackgroundColor(0xff123b63);
        root.addView(h);
    }

    TextView label(String s, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(0xff182433);
        t.setPadding(5, 9, 5, 9);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    EditText field(String hint) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(16);
        e.setHint(hint);
        e.setPadding(12, 8, 12, 8);
        e.setBackgroundColor(0xffffffff);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 5, 0, 5);
        root.addView(e, p);
        return e;
    }

    Button button(String s, Runnable action) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 5, 0, 5);
        root.addView(b, p);
        return b;
    }

    void info(String s) { root.addView(label(s, 15, false)); }
    String money(double n) { return String.format(Locale.US, "%,.0f Ks", n); }
    String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }
    String monthStart() { return new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date()) + "-01"; }
    String yearStart() { return new SimpleDateFormat("yyyy", Locale.US).format(new Date()) + "-01-01"; }

    void showHome() {
        screen("Mobile Supplier POS");
        info("Supplier အကြွေး စုစုပေါင်း");
        root.addView(label(money(db.totalBalance()), 25, true));
        info("ယနေ့  " + today());
        button("Supplier အသစ်ထည့်ရန်", () -> showSuppliers());
        button("အကြွေးဝယ်စာရင်း ထည့်ရန်", () -> chooseSupplier("PURCHASE"));
        button("Supplier ငွေရှင်းရန်", () -> chooseSupplier("PAYMENT"));
        button("Supplier စာရင်းနှင့် လက်ကျန်", () -> showSuppliers());
        button("Supplier တစ်ဦးချင်း Ledger", () -> chooseLedger());
        button("လချုပ် / နှစ်ချုပ် Report", () -> showReports());
        button("အရောင်းအဝယ် မှတ်တမ်းအားလုံး", () -> showHistory());
        info("မှတ်ချက် - စာရင်းများကို ဖုန်းထဲတွင် Offline သိမ်းဆည်းထားပါသည်။");
    }

    void showSuppliers() {
        screen("Supplier စာရင်း");
        EditText n = field("Supplier အမည်");
        EditText p = field("ဖုန်းနံပါတ်");
        EditText a = field("လိပ်စာ (မဖြည့်လည်းရ)");
        button("Supplier သိမ်းရန်", () -> {
            String name = n.getText().toString().trim();
            if (name.isEmpty()) { toast("Supplier အမည်ထည့်ပါ"); return; }
            db.addSupplier(name, p.getText().toString().trim(), a.getText().toString().trim());
            toast("Supplier သိမ်းပြီးပါပြီ");
            showSuppliers();
        });
        info("ရှိပြီးသား Supplier များ");
        Cursor c = db.suppliers();
        while (c.moveToNext()) {
            long id = c.getLong(0);
            String name = c.getString(1), phone = c.getString(2);
            double bal = c.getDouble(4);
            button(name + " | " + phone + "\nကျန်ငွေ " + money(bal), () -> supplierMenu(id, name));
        }
        c.close();
        button("ပင်မစာမျက်နှာ", () -> showHome());
    }

    void supplierMenu(long id, String name) {
        chosen = id; chosenName = name;
        screen(name);
        info("လက်ကျန်အကြွေး: " + money(db.balance(id)));
        button("အကြွေးဝယ်စာရင်းထည့်ရန်", () -> showPurchase(id, name));
        button("ငွေရှင်းရန်", () -> showPayment(id, name));
        button("Ledger ကြည့်ရန်", () -> showLedger(id, name));
        button("Supplier ပြင်ဆင်ရန်", () -> editSupplier(id, name));
        button("နောက်သို့", () -> showSuppliers());
    }

    void editSupplier(long id, String oldName) {
        screen("Supplier ပြင်ဆင်ရန်");
        EditText n = field("Supplier အမည်"); n.setText(oldName);
        EditText p = field("ဖုန်းနံပါတ်");
        EditText a = field("လိပ်စာ");
        Cursor c = db.getReadableDatabase().rawQuery("select phone,address from suppliers where id=?", new String[]{""+id});
        if (c.moveToFirst()) { p.setText(c.getString(0)); a.setText(c.getString(1)); } c.close();
        button("ပြင်ဆင်ချက်သိမ်းရန်", () -> {
            if (n.getText().toString().trim().isEmpty()) { toast("အမည်လိုအပ်သည်"); return; }
            db.updateSupplier(id,n.getText().toString().trim(),p.getText().toString(),a.getText().toString());
            supplierMenu(id,n.getText().toString().trim());
        });
        button("နောက်သို့", () -> supplierMenu(id,oldName));
    }

    void chooseSupplier(String kind) {
        screen(kind.equals("PURCHASE") ? "အကြွေးဝယ်ရန် Supplier ရွေးပါ" : "ငွေရှင်းရန် Supplier ရွေးပါ");
        Cursor c = db.suppliers();
        while (c.moveToNext()) {
            long id = c.getLong(0); String n = c.getString(1); double bal = c.getDouble(4);
            button(n + " | ကျန် " + money(bal), () -> {
                if (kind.equals("PURCHASE")) showPurchase(id,n); else showPayment(id,n);
            });
        }
        c.close();
        button("Supplier အသစ်ထည့်ရန်", () -> showSuppliers());
        button("ပင်မစာမျက်နှာ", () -> showHome());
    }

    void showPurchase(long id, String name) {
        screen("အကြွေးဝယ်စာရင်း");
        info("Supplier: " + name);
        EditText amt = field("အကြွေးဝယ် စုစုပေါင်း (Ks)");
        EditText inv = field("Invoice / ဘောင်ချာ နံပါတ်");
        EditText note = field("မှတ်ချက်");
        button("အကြွေးဝယ် သိမ်းရန်", () -> {
            double v = number(amt.getText().toString());
            if (v <= 0) { toast("မှန်ကန်သော ငွေပမာဏထည့်ပါ"); return; }
            db.purchase(id,v,inv.getText().toString(),note.getText().toString());
            toast("အကြွေးဝယ်စာရင်း သိမ်းပြီးပါပြီ");
            supplierMenu(id,name);
        });
        button("မလုပ်တော့ပါ", () -> supplierMenu(id,name));
    }

    void showPayment(long id, String name) {
        screen("Supplier ငွေရှင်း");
        info("Supplier: " + name);
        info("လက်ရှိကျန်ငွေ: " + money(db.balance(id)));
        EditText amt = field("ပေးချေငွေ (Ks)");
        EditText note = field("ငွေလွှဲနံပါတ် / မှတ်ချက်");
        TextView methodLabel = label("ငွေပေးချေမှုနည်းလမ်း",15,true); root.addView(methodLabel);
        Spinner method = new Spinner(this);
        String[] methods = {"Cash","KPay","WavePay","Bank Transfer","Other"};
        method.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, methods));
        root.addView(method);
        button("Auto FIFO ဖြင့် ငွေရှင်းမည်", () -> {
            double v = number(amt.getText().toString());
            if (v <= 0) { toast("ငွေပမာဏထည့်ပါ"); return; }
            if (v > db.balance(id) + 0.001) { toast("ကျန်ငွေထက် ပိုမိုပေးချေ၍မရပါ"); return; }
            db.payFIFO(id,v,method.getSelectedItem().toString(),note.getText().toString());
            toast("FIFO အလိုအလျောက် ခွဲဝေပြီးပါပြီ");
            supplierMenu(id,name);
        });
        button("Manual Invoice Allocation", () -> {
            double v = number(amt.getText().toString());
            if (v <= 0) { toast("ငွေပမာဏထည့်ပါ"); return; }
            if (v > db.balance(id) + 0.001) { toast("ကျန်ငွေထက် ပိုမိုပေးချေ၍မရပါ"); return; }
            showManualAllocation(id,name,v,method.getSelectedItem().toString(),note.getText().toString());
        });
        button("နောက်သို့", () -> supplierMenu(id,name));
    }

    void showManualAllocation(long sid, String name, double payment, String method, String note) {
        screen("Manual Payment Allocation");
        info("ပေးချေငွေ: " + money(payment));
        Cursor c = db.openBills(sid);
        ArrayList<Long> ids = new ArrayList<>();
        ArrayList<Double> due = new ArrayList<>();
        ArrayList<EditText> inputs = new ArrayList<>();
        while (c.moveToNext()) {
            long bid = c.getLong(0); double outstanding = c.getDouble(3);
            ids.add(bid); due.add(outstanding);
            info("Invoice " + c.getString(1) + " | " + c.getString(2) + " | ကျန် " + money(outstanding));
            EditText e = field("ဒီ Invoice အတွက် ခွဲပေးမည့်ငွေ");
            e.setInputType(8194);
            inputs.add(e);
        }
        c.close();
        if (ids.size()==0) { info("ခွဲဝေစရာ အကြွေး Invoice မရှိပါ"); button("နောက်သို့",()->showPayment(sid,name)); return; }
        button("Manual ခွဲဝေမှု သိမ်းရန်", () -> {
            double sum=0; double[] alloc=new double[ids.size()];
            for(int i=0;i<inputs.size();i++){
                alloc[i]=number(inputs.get(i).getText().toString());
                if(alloc[i]<0 || alloc[i]>due.get(i)+0.001){toast("Invoice ကျန်ငွေထက် မကျော်ရပါ");return;}
                sum+=alloc[i];
            }
            if(Math.abs(sum-payment)>0.01){toast("ခွဲဝေငွေစုစုပေါင်းသည် ပေးချေငွေနှင့် တူရပါမည်");return;}
            db.payManual(sid,payment,method,note,ids,alloc);
            toast("Manual Allocation သိမ်းပြီးပါပြီ");
            supplierMenu(sid,name);
        });
        button("နောက်သို့",()->showPayment(sid,name));
    }

    void chooseLedger() {
        screen("Ledger ကြည့်ရန် Supplier ရွေးပါ");
        Cursor c=db.suppliers();
        while(c.moveToNext()){long id=c.getLong(0);String n=c.getString(1);button(n+" | "+money(c.getDouble(4)),()->showLedger(id,n));}
        c.close(); button("ပင်မစာမျက်နှာ",()->showHome());
    }

    void showLedger(long id, String name) {
        screen("Supplier Ledger");
        info(name);
        info("လက်ကျန်အကြွေး: " + money(db.balance(id)));
        Cursor c=db.ledger(id);
        while(c.moveToNext()){
            String kind=c.getString(1), date=c.getString(2), ref=c.getString(3), memo=c.getString(4);
            double amount=c.getDouble(5);
            String title=kind.equals("PURCHASE")?"အကြွေးဝယ် +":"ငွေရှင်း -";
            root.addView(label(date+" | "+title+" "+money(amount)+"\n"+(ref==null?"":ref)+" "+(memo==null?"":memo),15,false));
        }
        c.close();
        button("ပင်မစာမျက်နှာ",()->showHome());
    }

    void showReports() {
        screen("လချုပ် / နှစ်ချုပ် Report");
        reportBlock("ယခုလ",monthStart());
        reportBlock("ယခုနှစ်",yearStart());
        button("ပင်မစာမျက်နှာ",()->showHome());
    }

    void reportBlock(String title,String start) {
        double purchases=db.sumKind("PURCHASE",start);
        double payments=db.sumKind("PAYMENT",start);
        root.addView(label(title,19,true));
        info("အကြွေးဝယ်စုစုပေါင်း: "+money(purchases));
        info("ငွေရှင်းစုစုပေါင်း: "+money(payments));
        info("အသားတင်တိုးလာသော အကြွေး: "+money(purchases-payments));
        Cursor c=db.supplierSummary(start);
        while(c.moveToNext()) info(c.getString(0)+" | ဝယ် "+money(c.getDouble(1))+" | ရှင်း "+money(c.getDouble(2)));
        c.close();
    }

    void showHistory() {
        screen("အရောင်းအဝယ် မှတ်တမ်း");
        Cursor c=db.allEntries();
        while(c.moveToNext()){
            String n=c.getString(0), k=c.getString(1), date=c.getString(2), ref=c.getString(3);
            root.addView(label(date+" | "+n+" | "+(k.equals("PURCHASE")?"အကြွေးဝယ်":"ငွေရှင်း")+" "+money(c.getDouble(4))+"\n"+(ref==null?"":ref),15,false));
        }
        c.close(); button("ပင်မစာမျက်နှာ",()->showHome());
    }

    double number(String s) {
        try { return Double.parseDouble(s.replace(",","").trim()); } catch(Exception e) { return -1; }
    }
    void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }

    class DB extends SQLiteOpenHelper {
        DB(Context c){super(c,"supplier_ledger.db",null,2);}
        public void onCreate(SQLiteDatabase d){
            d.execSQL("CREATE TABLE suppliers(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT,address TEXT,balance REAL DEFAULT 0)");
            d.execSQL("CREATE TABLE entries(id INTEGER PRIMARY KEY AUTOINCREMENT,sid INTEGER,kind TEXT,amount REAL,date TEXT,note TEXT,method TEXT,invoice_id INTEGER)");
            d.execSQL("CREATE TABLE bills(id INTEGER PRIMARY KEY AUTOINCREMENT,sid INTEGER,invoice TEXT,date TEXT,total REAL,paid REAL DEFAULT 0,note TEXT)");
            d.execSQL("CREATE TABLE allocations(id INTEGER PRIMARY KEY AUTOINCREMENT,payment_entry_id INTEGER,bill_id INTEGER,amount REAL)");
        }
        public void onUpgrade(SQLiteDatabase d,int old,int now){
            if(old<2){
                try{d.execSQL("ALTER TABLE suppliers ADD COLUMN address TEXT");}catch(Exception ignored){}
                try{d.execSQL("ALTER TABLE entries ADD COLUMN method TEXT");}catch(Exception ignored){}
                try{d.execSQL("ALTER TABLE entries ADD COLUMN invoice_id INTEGER");}catch(Exception ignored){}
                d.execSQL("CREATE TABLE IF NOT EXISTS bills(id INTEGER PRIMARY KEY AUTOINCREMENT,sid INTEGER,invoice TEXT,date TEXT,total REAL,paid REAL DEFAULT 0,note TEXT)");
                d.execSQL("CREATE TABLE IF NOT EXISTS allocations(id INTEGER PRIMARY KEY AUTOINCREMENT,payment_entry_id INTEGER,bill_id INTEGER,amount REAL)");
                Cursor c=d.rawQuery("SELECT id,sid,amount,date,note FROM entries WHERE kind='PURCHASE' AND (invoice_id IS NULL OR invoice_id=0)",null);
                while(c.moveToNext()){
                    long entryId=c.getLong(0); ContentValues v=new ContentValues();v.put("sid",c.getLong(1));v.put("invoice","OLD-"+entryId);v.put("date",c.getString(3));v.put("total",c.getDouble(2));v.put("paid",0);v.put("note",c.getString(4));long billId=d.insert("bills",null,v);
                    ContentValues link=new ContentValues();link.put("invoice_id",billId);d.update("entries",link,"id=?",new String[]{""+entryId});
                } c.close();
            }
        }
        Cursor suppliers(){return getReadableDatabase().rawQuery("SELECT id,name,phone,address,balance FROM suppliers ORDER BY name",null);}
        void addSupplier(String n,String p,String a){ContentValues v=new ContentValues();v.put("name",n);v.put("phone",p);v.put("address",a);getWritableDatabase().insert("suppliers",null,v);}
        void updateSupplier(long id,String n,String p,String a){ContentValues v=new ContentValues();v.put("name",n);v.put("phone",p);v.put("address",a);getWritableDatabase().update("suppliers",v,"id=?",new String[]{""+id});}
        double balance(long id){Cursor c=getReadableDatabase().rawQuery("SELECT balance FROM suppliers WHERE id=?",new String[]{""+id});double x=0;if(c.moveToFirst())x=c.getDouble(0);c.close();return x;}
        double totalBalance(){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(balance),0) FROM suppliers",null);c.moveToFirst();double x=c.getDouble(0);c.close();return x;}
        void purchase(long sid,double amount,String invoice,String note){
            SQLiteDatabase d=getWritableDatabase();d.beginTransaction();
            try{
                ContentValues e=new ContentValues();e.put("sid",sid);e.put("kind","PURCHASE");e.put("amount",amount);e.put("date",today());e.put("note",note);e.put("method","");long eid=d.insert("entries",null,e);
                ContentValues b=new ContentValues();b.put("sid",sid);b.put("invoice",invoice.trim().isEmpty()?"INV-"+eid:invoice.trim());b.put("date",today());b.put("total",amount);b.put("paid",0);b.put("note",note);long bid=d.insert("bills",null,b);
                ContentValues u=new ContentValues();u.put("invoice_id",bid);d.update("entries",u,"id=?",new String[]{""+eid});
                d.execSQL("UPDATE suppliers SET balance=balance+? WHERE id=?",new Object[]{amount,sid});
                d.setTransactionSuccessful();
            }finally{d.endTransaction();}
        }
        Cursor openBills(long sid){return getReadableDatabase().rawQuery("SELECT id,invoice,date,(total-paid) FROM bills WHERE sid=? AND total-paid>0.009 ORDER BY date,id",new String[]{""+sid});}
        void payFIFO(long sid,double amount,String method,String note){
            SQLiteDatabase d=getWritableDatabase();d.beginTransaction();
            try{
                ContentValues e=new ContentValues();e.put("sid",sid);e.put("kind","PAYMENT");e.put("amount",amount);e.put("date",today());e.put("note",note);e.put("method",method);long eid=d.insert("entries",null,e);
                double left=amount;
                Cursor c=d.rawQuery("SELECT id,total,paid FROM bills WHERE sid=? AND total-paid>0.009 ORDER BY date,id",new String[]{""+sid});
                while(c.moveToNext()&&left>0.009){
                    long bid=c.getLong(0);double due=c.getDouble(1)-c.getDouble(2);double part=Math.min(left,due);
                    addAllocation(d,eid,bid,part);left-=part;
                }
                c.close();
                if(left>0.01) throw new IllegalStateException("Invoice လက်ကျန်စာရင်းနှင့် Supplier balance မကိုက်ညီပါ။");
                d.execSQL("UPDATE suppliers SET balance=balance-? WHERE id=? AND balance>=?",new Object[]{amount,sid,amount});
                Cursor check=d.rawQuery("SELECT changes()",null);
                boolean updated=check.moveToFirst()&&check.getInt(0)==1;check.close();
                if(!updated) throw new IllegalStateException("Supplier လက်ကျန်ငွေ မလုံလောက်ပါ။");
                d.setTransactionSuccessful();
            }catch(Exception ex){toast(ex.getMessage()==null?"ငွေရှင်းမှု မအောင်မြင်ပါ":ex.getMessage());}
            finally{d.endTransaction();}
        }
        void payManual(long sid,double amount,String method,String note,ArrayList<Long> ids,double[] parts){
            SQLiteDatabase d=getWritableDatabase();d.beginTransaction();
            try{
                if(ids.size()!=parts.length) throw new IllegalArgumentException("Allocation data မကိုက်ညီပါ။");
                double allocated=0;
                for(int i=0;i<ids.size();i++){
                    if(parts[i]<0) throw new IllegalArgumentException("အနုတ်ငွေ မထည့်ရပါ။");
                    if(parts[i]>0.009){
                        Cursor bill=d.rawQuery("SELECT total-paid FROM bills WHERE id=? AND sid=?",new String[]{""+ids.get(i),""+sid});
                        if(!bill.moveToFirst()){bill.close();throw new IllegalArgumentException("Invoice သည် ဤ Supplier ၏စာရင်းမဟုတ်ပါ။");}
                        double due=bill.getDouble(0);bill.close();
                        if(parts[i]>due+0.001) throw new IllegalArgumentException("Invoice ကျန်ငွေထက် ပိုခွဲဝေ၍မရပါ။");
                    }
                    allocated+=parts[i];
                }
                if(Math.abs(allocated-amount)>0.01) throw new IllegalArgumentException("ခွဲဝေငွေစုစုပေါင်း မကိုက်ညီပါ။");
                Cursor bal=d.rawQuery("SELECT balance FROM suppliers WHERE id=?",new String[]{""+sid});
                boolean enough=bal.moveToFirst()&&bal.getDouble(0)+0.001>=amount;bal.close();
                if(!enough) throw new IllegalArgumentException("Supplier လက်ကျန်ငွေ မလုံလောက်ပါ။");
                ContentValues e=new ContentValues();e.put("sid",sid);e.put("kind","PAYMENT");e.put("amount",amount);e.put("date",today());e.put("note",note);e.put("method",method);long eid=d.insert("entries",null,e);
                for(int i=0;i<ids.size();i++)if(parts[i]>0.009)addAllocation(d,eid,ids.get(i),parts[i]);
                d.execSQL("UPDATE suppliers SET balance=balance-? WHERE id=? AND balance>=?",new Object[]{amount,sid,amount});
                d.setTransactionSuccessful();
            }catch(Exception ex){toast(ex.getMessage()==null?"ငွေရှင်းမှု မအောင်မြင်ပါ":ex.getMessage());}
            finally{d.endTransaction();}
        }
        void addAllocation(SQLiteDatabase d,long eid,long bid,double part){
            ContentValues a=new ContentValues();a.put("payment_entry_id",eid);a.put("bill_id",bid);a.put("amount",part);d.insert("allocations",null,a);
            d.execSQL("UPDATE bills SET paid=paid+? WHERE id=?",new Object[]{part,bid});
        }
        Cursor ledger(long sid){return getReadableDatabase().rawQuery("SELECT s.name,e.kind,e.date,COALESCE(b.invoice,''),e.note,e.amount FROM entries e JOIN suppliers s ON s.id=e.sid LEFT JOIN bills b ON b.id=e.invoice_id WHERE e.sid=? ORDER BY e.id DESC",new String[]{""+sid});}
        Cursor allEntries(){return getReadableDatabase().rawQuery("SELECT s.name,e.kind,e.date,COALESCE(b.invoice,e.method),e.amount FROM entries e JOIN suppliers s ON s.id=e.sid LEFT JOIN bills b ON b.id=e.invoice_id ORDER BY e.id DESC",null);}
        double sumKind(String kind,String start){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount),0) FROM entries WHERE kind=? AND date>=?",new String[]{kind,start});c.moveToFirst();double x=c.getDouble(0);c.close();return x;}
        Cursor supplierSummary(String start){return getReadableDatabase().rawQuery("SELECT s.name,COALESCE(SUM(CASE WHEN e.kind='PURCHASE' THEN e.amount ELSE 0 END),0),COALESCE(SUM(CASE WHEN e.kind='PAYMENT' THEN e.amount ELSE 0 END),0) FROM suppliers s LEFT JOIN entries e ON e.sid=s.id AND e.date>=? GROUP BY s.id ORDER BY s.name",new String[]{start});}
    }
}
