let button = document.querySelector('#addItem');
let ulList = document.querySelector('#cart');
let currentItems = document.querySelector('.cartItem');
console.log(ulList);
console.log(currentItems);
// console.log(document.querySelector('#messageContainer').getAttribute('data-message'))
let count = 0;


button.addEventListener('click', (event) => {
    let newListItem = document.createElement('li');
    let textField = createElement('itemName', 'text', 'name');
    textField.setAttribute('Placeholder', 'Item Name');
    newListItem.appendChild(textField);
    newListItem.classList.add('cartItem');
    let label = document.createElement('Label');
    label.style.marginLeft = "1em";
    label.textContent = 'Quantity:';
    let quantityField = createElement('quan', 'number', 'quantity');
    quantityField.style.position = 'right';
    newListItem.appendChild(label);
    newListItem.appendChild(quantityField);

    let label2 = document.createElement('Label');
    label2.style.marginLeft = "1em";
    label2.textContent = 'Price per Item:';
    let itemField = createElement('price', 'number', 'Price');
    newListItem.appendChild(label2);
    newListItem.appendChild(itemField);
    count++;
    ulList.appendChild(newListItem);
});

function createElement(className, type, value) {
    let elem = document.createElement('input');
    elem.setAttribute("type", type);
    elem.setAttribute("name", `${value}${count}`);
    elem.style.marginRight = '20px';
    elem.style.marginLeft = '20px';
    elem.classList.add(className);

    return elem;
}

// document.querySelector('#submitOrder').addEventListener('click',(event)=>{
//
//     }
// );

let priceUpdateBtns = document.getElementsByClassName('priceChangeBtn');

function updateItemPrice(event) {
    console.log('Called!')
    let itemID = event.target.id;
    itemID = Number.parseInt(itemID.split("_")[1]);
    let priceTextField = document.getElementById(`itemPrice_${itemID}`);
    let newPrice = priceTextField.value;
    fetch(`/item/${itemID}`, {
        method: 'PUT', headers: {
            "Content-Type": "application/json"
        }, body: JSON.stringify({'price': newPrice})
    })
        .then(res => {
            if (res.status === 200) {
                alert('Price Updated!');
                location.reload();
            } else
                alert('Error!');
        });
}

for (let btn of priceUpdateBtns)
    btn.addEventListener('click', updateItemPrice);