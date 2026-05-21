const Store = (() => {
    const STORAGE_KEY = 'maxxsport_cart';
    let _cart = JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]');
    const _listeners = [];

    function _save() {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(_cart));
        _listeners.forEach(fn => fn(_cart));
    }

    return {
        getCart() { return [..._cart]; },

        addItem(item) {
            const existing = _cart.find(i =>
                i.name === item.name && i.color === item.color
            );
            if (existing) {
                existing.qty++;
            } else {
                _cart.push({ ...item, qty: 1, id: Date.now() });
            }
            _save();
        },

        updateQty(id, delta) {
            const item = _cart.find(i => i.id === id);
            if (!item) return;
            item.qty += delta;
            if (item.qty <= 0) _cart = _cart.filter(i => i.id !== id);
            _save();
        },

        removeItem(id) {
            _cart = _cart.filter(i => i.id !== id);
            _save();
        },

        getTotal() {
            return _cart.reduce((sum, i) => sum + i.price * i.qty, 0);
        },

        getCount() {
            return _cart.reduce((sum, i) => sum + i.qty, 0);
        },

        onChange(fn) {
            _listeners.push(fn);
            fn(_cart);
        }
    };
})();
