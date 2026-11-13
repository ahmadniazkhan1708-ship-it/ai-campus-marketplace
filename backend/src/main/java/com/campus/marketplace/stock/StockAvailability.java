package com.campus.marketplace.stock;

import com.campus.marketplace.cart.InsufficientStockException;
import com.campus.marketplace.domain.Product;

public final class StockAvailability {

    private StockAvailability() {
    }

    public static int availableUnits(int physicalStock, long pendingReservedQuantity) {
        long available = physicalStock - pendingReservedQuantity;
        if (available < 0) {
            return 0;
        }
        if (available > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int) available;
    }

    public static void require(Product product, long pendingReservedQuantity, int requestedQuantity) {
        int available = availableUnits(product.getStock(), pendingReservedQuantity);
        if (requestedQuantity > available) {
            throw new InsufficientStockException(product.getId(), available, requestedQuantity);
        }
    }
}
