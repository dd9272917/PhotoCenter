const fs=require('fs'); const path=require('path'); const {sql,poolPromise}=require('./db'); const auth=require('./middleware/auth');
module.exports=async function(){const p=await poolPromise; await p.request().batch(fs.readFileSync(path.join(__dirname,'migrations/002-shared.sql'),'utf8'));
if(process.env.DEMO_MODE==='1'){
for(const [login,name,role] of [['admin','Администратор','Администратор'],['receiver','Приёмщик','Приёмщик'],['master','Мастер','Мастер'],['client','Клиент демо','Клиент']]){
const existing=await p.request().input('login',login).query('SELECT ID_Сотрудника FROM Сотрудник WHERE Логин=@login'); if(existing.recordset.length)continue;
const hash=await auth.hashPassword('123456'); const tx=new sql.Transaction(p); await tx.begin(); try {let cid=null;if(role==='Клиент'){cid=(await new sql.Request(tx).input('name',name).query('INSERT INTO Заказчик(ФИО) OUTPUT INSERTED.ID_Заказчика VALUES(@name)')).recordset[0].ID_Заказчика;}
await new sql.Request(tx).input('login',login).input('name',name).input('role',role).input('hash',hash).input('cid',sql.Int,cid).query('INSERT INTO Сотрудник(ФИО,Роль,Логин,Пароль,ID_Клиента) VALUES(@name,@role,@login,@hash,@cid)');await tx.commit();}catch(e){await tx.rollback();throw e;}
}
}
};
