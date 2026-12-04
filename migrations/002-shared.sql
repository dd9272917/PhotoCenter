IF COL_LENGTH(N'dbo.Сотрудник', N'Активен') IS NULL ALTER TABLE dbo.Сотрудник ADD Активен BIT NOT NULL DEFAULT 1;
IF COL_LENGTH(N'dbo.Сотрудник', N'ID_Клиента') IS NULL ALTER TABLE dbo.Сотрудник ADD ID_Клиента INT NULL REFERENCES dbo.Заказчик(ID_Заказчика);
IF COL_LENGTH(N'dbo.Заказ', N'ID_Мастера') IS NULL ALTER TABLE dbo.Заказ ADD ID_Мастера INT NULL REFERENCES dbo.Сотрудник(ID_Сотрудника);
IF COL_LENGTH(N'dbo.Заказ', N'Примечание') IS NULL ALTER TABLE dbo.Заказ ADD Примечание NVARCHAR(1000) NULL;
IF COL_LENGTH(N'dbo.Заказ', N'ДатаПриёма') IS NULL ALTER TABLE dbo.Заказ ADD ДатаПриёма DATETIME NULL;
IF COL_LENGTH(N'dbo.Заказ', N'ДатаГотовности') IS NULL ALTER TABLE dbo.Заказ ADD ДатаГотовности DATETIME NULL;
IF OBJECT_ID(N'dbo.Акция', 'U') IS NULL CREATE TABLE dbo.Акция (id INT IDENTITY PRIMARY KEY, serviceId INT NOT NULL REFERENCES dbo.Услуга(ID_Услуги), title NVARCHAR(150) NOT NULL, discount DECIMAL(5,2) NOT NULL CHECK(discount>0 AND discount<=100), starts DATE NOT NULL, ends DATE NOT NULL, CONSTRAINT CK_Promotion_Dates CHECK(ends>=starts));
IF OBJECT_ID(N'dbo.ДенежныйРасход', 'U') IS NULL CREATE TABLE dbo.ДенежныйРасход (id INT IDENTITY PRIMARY KEY, category NVARCHAR(100) NOT NULL, amount DECIMAL(10,2) NOT NULL CHECK(amount>0), date DATE NOT NULL, note NVARCHAR(500) NULL);
IF OBJECT_ID(N'dbo.ФотоЗаказа', 'U') IS NULL CREATE TABLE dbo.ФотоЗаказа (orderId INT PRIMARY KEY REFERENCES dbo.Заказ(ID_Заказа) ON DELETE CASCADE, mime VARCHAR(30) NOT NULL, data VARBINARY(MAX) NOT NULL);
ALTER TABLE dbo.Сотрудник ALTER COLUMN Пароль NVARCHAR(255) NOT NULL;

