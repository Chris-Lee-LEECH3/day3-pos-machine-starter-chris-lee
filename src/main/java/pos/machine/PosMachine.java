package pos.machine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PosMachine {
    public String printReceipt(List<String> barcodes) {
        return null;
    }

    public List<ReceiptItem> decodeToItems(List<String> barcodes) {
        List<Item> items = ItemsLoader.loadAllItems();
        List<ReceiptItem> result = new ArrayList<>();
        Map<String, Integer> barcodeItems = new HashMap<>();

        // ID the barcode belongs to which item
        barcodes.stream().forEach(barcode -> {
            Item item = items.stream().filter(iter -> iter.getBarcode().equals(barcode)).findFirst().orElseThrow();
            String itemName = item.getName();
            if (barcodeItems.containsKey(itemName)) {
                barcodeItems.put(itemName, barcodeItems.get(itemName) + 1);
            } else {
                barcodeItems.put(item.getName(), 1);
            }
        });

        // Create the
        for (String key: barcodeItems.keySet()) {
            Integer count = barcodeItems.get(key);
            Item item = items.stream().filter(iter -> iter.getName().equals(key)).findFirst().orElseThrow();
            ReceiptItem receiptItem = new ReceiptItem(key, count, item.getPrice(), 0);
            result.add(receiptItem);
        }

        return result;
    }


}
