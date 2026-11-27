package com.example.pcstore;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class ProductAdapter extends BaseAdapter {

    private final Context context;
    private final ArrayList<Product> products;

    public ProductAdapter(Context context,
                          ArrayList<Product> products) {

        this.context = context;
        this.products = products;
    }

    @Override
    public int getCount() {
        return products.size();
    }

    @Override
    public Object getItem(int position) {
        return products.get(position);
    }

    @Override
    public long getItemId(int position) {
        return products.get(position).id;
    }

    @Override
    public View getView(int position,
                        View convertView,
                        ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_product, parent, false);
        }

        Product product = products.get(position);

        TextView icon = convertView.findViewById(R.id.productIcon);
        TextView name = convertView.findViewById(R.id.productName);
        TextView category = convertView.findViewById(R.id.productCategory);
        TextView price = convertView.findViewById(R.id.productPrice);
        TextView quantity = convertView.findViewById(R.id.productQuantity);

        name.setText(product.name);
        category.setText(product.category);

        price.setText(
                String.format("%,d ₸", product.price)
        );

        quantity.setText(
                "Қоймада: " + product.quantity + " дана"
        );

        switch (product.category) {

            case "Видеокарта":
                icon.setText("🎮");
                break;

            case "Процессор":
                icon.setText("⚙️");
                break;

            case "Жедел жад":
                icon.setText("🔧");
                break;

            case "SSD":
                icon.setText("💾");
                break;

            case "Ноутбук":
                icon.setText("💻");
                break;

            case "Аналық тақша":
                icon.setText("🔌");
                break;

            case "Қуат көзі":
                icon.setText("⚡");
                break;

            case "Монитор":
                icon.setText("🖥️");
                break;

            default:
                icon.setText("📦");
                break;
        }

        return convertView;
    }
}