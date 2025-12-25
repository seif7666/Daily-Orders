// let selector=document.querySelector('#restaurantSelect');
// let id=0;
// selector
//     .addEventListener("change",(event)=>{
//         console.log(selector.selectedIndex);
//         console.log(selector.options[selector.selectedIndex].value);
//         id=selector.options[selector.selectedIndex].value;
//     });
//
// document.querySelector('#submit').addEventListener('click',(ev)=> {
//     console.log('Fetching....')
//     console.log(`/createNewOrder/${id}`)
//     fetch(`/createNewOrder/${id}`, {redirect: 'follow'})
//         .then(data => {
//                 console.log(data);
//                 window.location.href = data.redirect;
//             }
//         );
// }
// );
