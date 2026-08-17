(ns metabase.driver.lumi
  (:require
   [clojure.string :as str]
   [metabase.driver :as driver]
   [metabase.driver-api.core :as driver-api]
   [metabase.driver.sql-jdbc.connection :as sql-jdbc.conn]
   [metabase.driver.sql-jdbc.sync :as sql-jdbc.sync]))

(driver/register! :lumi :parent :sql-jdbc)

(defmethod sql-jdbc.sync/database-type->base-type :lumi
  [_ database-type]
  (get {:VARCHAR   :type/Text
        :STRING    :type/Text
        :INTEGER   :type/Integer
        :BIGINT    :type/BigInteger
        :LONG      :type/BigInteger
        :FLOAT     :type/Float
        :DOUBLE    :type/Decimal
        :TIMESTAMP :type/DateTime
        :DATE      :type/Date}
       (keyword database-type)
       :type/Text))

(defmethod sql-jdbc.conn/connection-details->spec :lumi
  [_ {:keys [host port password]
      :or   {host "localhost", port 443}
      :as   details}]
  (let [clean-host (str/replace (str host) #"^https?://" "")
        key-val    (or (try (driver-api/secret-value-as-string :lumi details "api-key")
                            (catch Throwable _ nil))
                       (when (string? password) password)
                       "")]
    {:classname   "io.imply.lumi.LumiDriver"
     :subprotocol "lumi"
     :subname     (str "//" clean-host ":" port)
     :password    key-val
     :api-key     key-val}))
