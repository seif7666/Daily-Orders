let settleButtons= document.getElementsByClassName('btn-settle');
let cookie= document.cookie;
function settleOrder(event){
    let orderId= Number.parseInt(event.target.id.split("_")[1]);
    console.log(orderId);
    console.log(cookie);
    fetch(`/order/${orderId}/settle`,{method: 'PUT',credentials: 'include'})
        .then(response=>{
            if(response.status===200) {
                alert("Order Settled Successfully!");
                location.reload();
            }
            return response.text();
        }).then(text=>{
            console.log(text);
    });
}
for (let button of settleButtons)
    button.addEventListener('click',settleOrder);
