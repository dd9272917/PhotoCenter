const router = require('express').Router();
const {sql,poolPromise} = require('../db');
const asyncHandler = require('../utils/asyncHandler');
const AppError = require('../utils/AppError');
const auth = require('../middleware/auth');
router.use((req,res,next) => {res.set('Cache-Control','no-store');next();});
router.post('/login',auth.loginLimit,asyncHandler(async(req,res) => {
  const {login,password} = req.body;
  if (typeof login !== 'string' || !login.trim() || login.trim().length > 50 || typeof password !== 'string' || !password || password.length > 256) {
    throw new AppError(400,'Введите логин и пароль.');
  }
  const pool = await poolPromise;
  const result = await pool.request().input('login',sql.NVarChar(50),login.trim())
    .query('SELECT ID_Сотрудника, ФИО, Роль, Логин, Пароль, Активен, ID_Клиента FROM Сотрудник WHERE Логин=@login');
  const employee = result.recordset[0];
  // Perform a password derivation even for unknown users.
  const stored = employee ? employee.Пароль : `scrypt$${'0'.repeat(32)}$${'0'.repeat(128)}`;
  const valid = await auth.verifyPassword(password,stored);
  if (!employee || !valid || !employee.Активен) throw new AppError(401,'Неверный логин или пароль.');
  if (!employee.Пароль.startsWith('scrypt$')) {
    const hash = await auth.hashPassword(password);
    try {
      await pool.request().input('id',sql.Int,employee.ID_Сотрудника).input('hash',sql.NVarChar(255),hash)
        .query('UPDATE Сотрудник SET Пароль=@hash WHERE ID_Сотрудника=@id');
    } catch (error) {
      if ([8152, 2628].includes(error.number)) {
        throw new AppError(503,'Нужно обновить поле пароля в базе. В папке приложения выполните: node scripts/migrate-auth.js');
      }
      throw error;
    }
  }
  const actual = ({Администратор:'admin',Приёмщик:'receiver',Кассир:'receiver',Мастер:'master',Дизайнер:'master',Клиент:'client'})[employee.Роль];
  if (!actual || (req.body.role && req.body.role !== actual)) throw new AppError(403,'Выберите правильный тип аккаунта.');
  const user = {ID_Клиента:employee.ID_Клиента,ID_Сотрудника:employee.ID_Сотрудника,ФИО:employee.ФИО,Роль:employee.Роль,Логин:employee.Логин};
  auth.setSession(req,res,user);
  res.json(user);
}));
router.post('/register',auth.loginLimit,asyncHandler(async(req,res)=>{
  const {name,login,password}=req.body;
  if(typeof name!=='string'||!name.trim()||name.length>150||typeof login!=='string'||! /^[a-zA-Z0-9_.-]{3,50}$/.test(login)||typeof password!=='string'||password.length<6||password.length>256)throw new AppError(400,'Имя, логин (3–50 латинских символов), пароль (6–256 символов).');
  const pool=await poolPromise; const hash=await auth.hashPassword(password); const tx=new sql.Transaction(pool); await tx.begin();
  try{const cid=(await new sql.Request(tx).input('name',name.trim()).query('INSERT INTO Заказчик(ФИО) OUTPUT INSERTED.ID_Заказчика VALUES(@name)')).recordset[0].ID_Заказчика;
  await new sql.Request(tx).input('name',name.trim()).input('login',login).input('hash',hash).input('cid',sql.Int,cid).query("INSERT INTO Сотрудник(ФИО,Роль,Логин,Пароль,ID_Клиента) VALUES(@name,N'Клиент',@login,@hash,@cid)");await tx.commit();res.status(201).json({ok:true});}catch(e){await tx.rollback();if([2601,2627].includes(e.number))throw new AppError(409,'Логин уже занят');throw e;}
}));
router.get('/me',auth.requireAuth,(req,res) => res.json(req.user));
router.post('/logout',(req,res) => {auth.logout(req,res);res.sendStatus(204);});
module.exports = router;
