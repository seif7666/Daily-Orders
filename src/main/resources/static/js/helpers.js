export const updatePrice= (itemID,price)=>{
    fetch(`/item/${itemID}`, {
        method: 'PUT', headers: {
            "Content-Type": "application/json"
        }, body: JSON.stringify({'price': price})
    })
        .then(res => {
            if (res.status === 200) {
                alert('Price Updated!');
                location.reload();
            } else
                alert('Error!');
        });
};

