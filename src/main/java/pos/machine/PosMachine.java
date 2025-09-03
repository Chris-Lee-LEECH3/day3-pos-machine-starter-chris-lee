package pos.machine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PosMachine {
    public String printReceipt(List<String> barcodes) {
        List<ReceiptItem> receiptItems = decodeToItems(barcodes);
        Receipt receipt = calculateCost(receiptItems);
        return renderReceipt(receipt);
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

    public Receipt calculateCost(List<ReceiptItem> receiptItems) {
        return new Receipt(calculateItemsCost(receiptItems), calculateTotalCost(receiptItems));
    }

    public List<ReceiptItem> calculateItemsCost(List<ReceiptItem> receiptItems) {
        return receiptItems.stream()
                .map(receiptItem -> {
                    receiptItem.setSubTotal(receiptItem.getQuantity() * receiptItem.getUnitPrice());
                    return receiptItem;
                })
                .collect(Collectors.toList());
    }

    public int calculateTotalCost(List<ReceiptItem> receiptItems) {
        int totalCost = 0;

        for (ReceiptItem receiptItem : receiptItems) {
            totalCost += receiptItem.getSubTotal();
        }

        return  totalCost;
    }

    public String renderReceipt(Receipt receipt) {
        return generateReceipt(generateItemsReceipt(receipt), receipt.getTotalPrice());
    }

    public String generateItemsReceipt(Receipt receipt) {
        StringBuilder itemsReceipt = new StringBuilder();

        receipt.getReceiptItems().forEach(receiptItem ->
                itemsReceipt.append("Name: " + receiptItem.getName() + ", Quantity: " + receiptItem.getQuantity()  +
                        ", Unit price: " + receiptItem.getUnitPrice() + " (yuan), Subtotal: " + receiptItem.getSubTotal() + " (yuan)\n")
        );

        return itemsReceipt.toString();
    }

    public String generateReceipt(String itemsReceipt, int totalPrice) {
        StringBuilder receipt = new StringBuilder();

        receipt.append("***<store earning no money>Receipt***\n");
        receipt.append(itemsReceipt);

        receipt.append("----------------------\n");
        receipt.append("Total: " + totalPrice + " (yuan)\n");
        receipt.append("**********************");

        return receipt.toString();
    }


}
